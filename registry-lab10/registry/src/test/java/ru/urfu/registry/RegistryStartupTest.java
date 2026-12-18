package ru.urfu.registry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Sql("/test-students.sql")
class RegistryStartupTest {

    @Autowired
    private StudentService students;

    @Test
    void loadsThreeSeedRecords() {
        assertThat(students.list()).extracting(StudentResponse::id).containsExactly(1L, 2L, 3L);
    }
}
