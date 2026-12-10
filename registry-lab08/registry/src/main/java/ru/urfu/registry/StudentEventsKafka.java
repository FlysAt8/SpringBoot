package ru.urfu.registry;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Profile("lab08")
class   StudentEventsKafka {

    private static final Logger log = LoggerFactory.getLogger(StudentEventsKafka.class);
    static final String TOPIC = "registry.student-created.v1";

    private final KafkaTemplate<Long, StudentCreated> kafka;

    StudentEventsKafka(KafkaTemplate<Long, StudentCreated> kafka) {
        this.kafka = kafka;
    }

    @Bean
    NewTopic studentCreatedTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(StudentCreated event) {
        Long id = event.studentId();
        try {
            kafka.send(TOPIC, id, event).whenComplete((result, failure) -> {
                if (failure == null) {
                    var record = result.getRecordMetadata();
                    log.info("KAFKA_SENT studentId={} partition={} offset={}",
                            id, record.partition(), record.offset());
                } else {
                    log.warn("KAFKA_SEND_FAILED studentId={}", id, failure);
                }
            });
        } catch (RuntimeException failure) {
            // Kafka can fail before returning a Future, for example on a metadata timeout.
            log.warn("KAFKA_SEND_FAILED studentId={}", id, failure);
        }
    }

    @KafkaListener(topics = TOPIC)
    public void receive(ConsumerRecord<Long, StudentCreated> record) {
        log.info("KAFKA_RECEIVED studentId={} key={} partition={} offset={}",
                record.value().studentId(), record.key(), record.partition(), record.offset());
    }
}
