package hei.school.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.model.Exercise;
import hei.school.service.ExerciseService;

@RestController
public class ExerciseController {

    @Autowired
    private ExerciseService exerciseService;

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return exerciseService.listExercises();
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        Exercise ex = exerciseService.getExerciseOrNull(id);
        if (ex == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
        }
        return ResponseEntity.ok(ex);
    }

    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        ExerciseService.CreateExerciseResult res = exerciseService.createExercise(body);
        if (!res.ok) {
            return ResponseEntity.status(res.statusCode).body(Map.of("error", res.error));
        }
        return ResponseEntity.status(res.statusCode).body(res.body);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        ExerciseService.StartResult res = exerciseService.startExercise(id, body);
        if (!res.ok) {
            return ResponseEntity.status(res.statusCode).body(Map.of("error", res.error));
        }
        return ResponseEntity.status(res.statusCode).body(res.body);
    }
}
