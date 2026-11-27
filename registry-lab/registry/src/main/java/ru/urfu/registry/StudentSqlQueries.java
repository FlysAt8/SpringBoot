package ru.urfu.registry;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class StudentSqlQueries {

    private final JdbcClient jdbc;

    StudentSqlQueries(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<Long> findIdsByFaculty(String faculty) {
        // ЛР 7: выполните SQL через jdbc и верните список идентификаторов.
        return jdbc.sql("""
                    select id from students where faculty = :faculty order by id
                """)
                .param("faculty", faculty)
                .query(Long.class)
                .list();
    }
}
