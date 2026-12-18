package ru.urfu.registry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class StudentPageController {

    private final StudentService students;

    StudentPageController(StudentService students) {
        this.students = students;
    }

    @InitBinder("student")
    void trimFormFields(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/")
    String home() {
        return "redirect:/students";
    }

    @GetMapping("/students")
    String list(Model model, HttpServletRequest request) {
        model.addAttribute("students", students.list());
        model.addAttribute("canCreate", request.isUserInRole("ADMIN"));
        return "students/list";
    }

    @GetMapping("/students/new")
    String form(Model model) {
        model.addAttribute("student", new StudentRequest(null, null, null, null, null));
        return "students/form";
    }

    @PostMapping("/students")
    String create(@Valid @ModelAttribute("student") StudentRequest student,
            BindingResult errors) {
        if (errors.hasErrors()) {
            return "students/form";
        }
        // ЛР 10: сохраните запись и перенаправьте на список.
        students.create(student);
        return "redirect:/students";
    }
}
