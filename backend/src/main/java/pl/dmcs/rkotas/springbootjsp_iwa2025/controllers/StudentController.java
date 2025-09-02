package pl.dmcs.rkotas.springbootjsp_iwa2025.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;

@Controller
@CrossOrigin(origins = "http://localhost:4200")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/student")
    public String studentForm(Model model) {
        model.addAttribute("student", new Student());
        return "student";
    }

    @PostMapping("/addStudent.html")
    public String addStudent(@ModelAttribute("student") Student student) {
        studentRepository.save(student); // Asegura que Student tenga Address y User si es necesario
        return "redirect:/student";
    }
}
