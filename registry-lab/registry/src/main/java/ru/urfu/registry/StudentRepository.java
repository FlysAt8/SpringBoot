package ru.urfu.registry;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StudentRepository extends JpaRepository<Student, Long> {

    // ЛР 7: замените метод с телом на объявление с @Query.
    @Query("""
        select s.id from Student s
        where s.faculty = :faculty order by s.id
        """)
    List<Long> findIdsByFacultyJpql(@Param("faculty") String faculty);

    @Query("""
        select s.id from Student s
        where s.faculty = :faculty and s.age >= :minAge
        order by s.id
        """)
    List<Long> findIdsByFacultyAndMinAge(@Param("faculty") String faculty,
                                         @Param("minAge") int minAge
    );

    // ЛР 7: оставьте объявление метода без default и без тела.
    List<Student> findByFacultyOrderById(String faculty);
}
