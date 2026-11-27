package ru.urfu.registry;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class StudentService {

    private final StudentRepository students;

    StudentService(StudentRepository students) {
        this.students = students;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> list() {
        return students.findAll(Sort.by("id")).stream().map(StudentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse get(long id) {
        return StudentResponse.from(requireStudent(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        var student = new Student(request.name().strip(), request.surname().strip(),
                request.faculty().strip(), request.age());
        return StudentResponse.from(students.save(student));
    }

    @Transactional
    public StudentResponse update(long id, StudentRequest request) {
        Student student = requireStudent(id);
        student.changeDetails(request.name().strip(), request.surname().strip(),
                request.faculty().strip(), request.age());
        return StudentResponse.from(student);
    }

    @Transactional
    public void delete(long id) {
        students.delete(requireStudent(id));
    }

    private Student requireStudent(long id) {
        return students.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден"));
    }
}
