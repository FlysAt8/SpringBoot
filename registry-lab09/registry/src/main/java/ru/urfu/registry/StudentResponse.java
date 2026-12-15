package ru.urfu.registry;

record StudentResponse(Long id, String name, String surname, String faculty, int age, String email) {

    static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(), student.getName(), student.getSurname(),
                student.getFaculty(), student.getAge(), student.getEmail());
    }
}
