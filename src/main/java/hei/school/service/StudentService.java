package hei.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hei.school.model.StudentRow;
import hei.school.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeReport gradeReport;

    public StudentService(StudentRepository studentRepository, GradeReport gradeReport) {
        this.studentRepository = studentRepository;
        this.gradeReport = gradeReport;
    }

    public List<StudentRow> listStudents() {
        return studentRepository.findAll();
    }

    public Object buildTranscriptOrNull(long studentId) {
        return gradeReport.build(studentId);
    }
}
