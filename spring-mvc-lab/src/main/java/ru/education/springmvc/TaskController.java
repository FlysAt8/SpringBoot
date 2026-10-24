package ru.education.springmvc;

import java.time.OffsetDateTime;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskController {

    @GetMapping(
        value = "/about",
        produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8"
    )
    public String about(){
        return "Студент: Федоров А.Д.\nГруппа: РИМ-250950";
    }

    @GetMapping(
        value = "/time",
        produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8"
    )   
    public String time(){
        return "Текущее время: " + OffsetDateTime.now().toString();
    }

    @GetMapping(
        value = "/repeat",
        produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8"
    )   
    public String repeat(
        @RequestParam (name = "text") String text,
        @RequestParam (name = "count") int count){
        return text.repeat(count);
    }
}
