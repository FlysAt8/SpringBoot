package ru.urfu.mongodemo;

import org.springframework.data.mongodb.repository.MongoRepository;

interface StudentProfileRepository extends MongoRepository<StudentProfile, Long> {
}
