package ru.urfu.registry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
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

    @Test
    void findsIdsByFacultyAndMinAge() {
        assertThat(studentRepository.findIdsByFacultyAndMinAge("IT", 21))
                .containsExactly(2L);

        assertThat(studentRepository.findIdsByFacultyAndMinAge("IT", 22))
                .containsExactly(2L);

        assertThat(studentRepository.findIdsByFacultyAndMinAge("IT", 23))
                .isEmpty();
    }
}
