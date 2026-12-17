package hei.school.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.model.SubmissionView;
import hei.school.service.GradingPolicy;
import hei.school.service.SubmissionService;

@RestController
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<?> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        SubmissionService.SubmitResult res = submissionService.submit(id, body);
        if (!res.ok) {
            return ResponseEntity.status(res.statusCode).body(Map.of("error", res.error));
        }
        return ResponseEntity.status(res.statusCode).body(res.body);
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        SubmissionView view = submissionService.getSubmissionOrNull(id);
        if (view == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Soumission introuvable"));
        }
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("id", view.id());
        result.put("exercise", view.exerciseTitle());
        result.put("studentId", view.studentId());
        result.put("content", view.content());
        result.put("repoUrl", view.repoUrl());
        result.put("submittedAt", view.submittedAt());
        result.put("late", view.deadline() != null && view.submittedAt().toLocalDate().isAfter(view.deadline()));
        if (view.rawPoints() != null) {
            BigDecimal raw = view.rawPoints();
            BigDecimal max = view.maxPoints();
            result.put("rawPoints", raw.doubleValue());
            long daysLate = GradingPolicy.computeDaysLate(view.deadline(), view.submittedAt());
            result.put("grade", GradingPolicy.computeGradeForSubmissionController(raw.doubleValue(), max.doubleValue(), daysLate));
            result.put("feedback", view.feedback());
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<?> grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        SubmissionService.GradeResult res = submissionService.gradeSubmission(id, body);
        if (!res.ok) {
            return ResponseEntity.status(res.statusCode).body(Map.of("error", res.error));
        }
        return ResponseEntity.status(res.statusCode).body(res.body);
    }
}
