package ru.urfu.mongodemo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record Contacts(
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 80) String city) {
}
