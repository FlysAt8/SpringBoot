package ru.urfu.mongodemo;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// ЛР 7: укажите имя коллекции через @Document.
@Document("student_profiles")
record StudentProfile(@Id Long id, Contacts contacts, List<String> interests) {
}
