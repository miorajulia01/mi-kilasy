package hei.school.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import hei.school.model.StudentRow;
import hei.school.service.StudentService;

@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public List<StudentRow> list() {
        return studentService.listStudents();
    }

    @GetMapping("/students/{id}/transcript")
    public ResponseEntity<?> transcript(@PathVariable long id) {
        Object report = studentService.buildTranscriptOrNull(id);
        if (report == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Étudiant introuvable"));
        }
        return ResponseEntity.ok(report);
    }
}
