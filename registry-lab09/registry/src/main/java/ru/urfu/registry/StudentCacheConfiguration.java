package ru.urfu.registry;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

@Configuration(proxyBeanMethods = false)
@EnableCaching
@Profile("lab08")
class StudentCacheConfiguration {

    @Bean
    RedisCacheManager studentCacheManager(RedisConnectionFactory connectionFactory,
            @Value("${lab08.cache.ttl}") Duration ttl,
            @Value("${lab09.cache.namespace:h2}") String namespace) {
        RedisCacheConfiguration students = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .computePrefixWith(name -> "lab09:" + namespace + ":" + name + "::")
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new JacksonJsonRedisSerializer<>(StudentResponse.class)));

        return RedisCacheManager.builder(connectionFactory)
                .withCacheConfiguration("students", students)
                .disableCreateOnMissingCache()
                .transactionAware()
                .build();
    }
}
