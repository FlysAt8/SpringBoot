package ru.urfu.registry;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository students;
    private final ApplicationEventPublisher events;

    StudentService(StudentRepository students, ApplicationEventPublisher events) {
        this.students = students;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> list() {
        return students.findAll(Sort.by("id")).stream().map(StudentResponse::from).toList();
    }

    // ЛР 8: добавьте @Cacheable на метод get.
    @Cacheable(cacheNames = "students", key = "#p0")
    @Transactional(readOnly = true)
    public StudentResponse get(long id) {
        StudentResponse result = StudentResponse.from(requireStudent(id));
        log.info("DB_READ studentId={}", id);
        return result;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        var student = new Student(request.name().strip(), request.surname().strip(),
                request.faculty().strip(), request.age());
        StudentResponse result = StudentResponse.from(students.save(student));
        // ЛР 8: опубликуйте StudentCreated через events.
        events.publishEvent(new StudentCreated(result.id()));
        return result;
    }

    // ЛР 8: добавьте @CacheEvict на метод update.
    @CacheEvict(cacheNames = "students", key = "#p0")
    @Transactional
    public StudentResponse update(long id, StudentRequest request) {
        Student student = requireStudent(id);
        student.changeDetails(request.name().strip(), request.surname().strip(),
                request.faculty().strip(), request.age());
        return StudentResponse.from(student);
    }

    // ЛР 8: добавьте @CacheEvict на метод delete.
    @CacheEvict(cacheNames = "students", key = "#p0")
    @Transactional
    public void delete(long id) {
        students.delete(requireStudent(id));
    }

    private Student requireStudent(long id) {
        return students.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден"));
    }
}
