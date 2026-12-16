package hei.school;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeReport gradeReport;

    public StudentService(StudentRepository studentRepository, GradeReport gradeReport) {
        this.studentRepository = studentRepository;
        this.gradeReport = gradeReport;
    }

    public List<Map<String, Object>> listStudents() {
        return studentRepository.findAll();
    }

    public Map<String, Object> buildTranscriptOrNull(long studentId) {
        return gradeReport.build(studentId);
    }
}
