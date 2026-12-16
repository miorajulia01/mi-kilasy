package hei.school;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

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
        Map<String, Object> res = submissionService.getSubmissionOrNull(id);
        if (res == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Soumission introuvable"));
        }
        return ResponseEntity.ok(res);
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
