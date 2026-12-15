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
class StudentQueryChecksIT {

    @Autowired
    private StudentComparisonController comparison;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void comparesAllThreeWays() {
        assertThat(comparison.compare("IT")).satisfies(result -> {
            assertThat(result.jdbc()).containsExactly(1L, 2L);
            assertThat(result.jpql()).containsExactly(1L, 2L);
            assertThat(result.derived()).containsExactly(1L, 2L);
        });
        assertThat(comparison.compare("Math")).satisfies(result -> {
            assertThat(result.jdbc()).containsExactly(3L);
            assertThat(result.jpql()).containsExactly(3L);
            assertThat(result.derived()).containsExactly(3L);
        });
    }

    @Test
    void unknownFacultyReturnsEmptyLists() {
        assertThat(comparison.compare("Unknown")).satisfies(result -> {
            assertThat(result.jdbc()).isEmpty();
            assertThat(result.jpql()).isEmpty();
            assertThat(result.derived()).isEmpty();
        });
    }
}
