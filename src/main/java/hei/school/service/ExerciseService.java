package hei.school.service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import hei.school.dto.CreatedExerciseResponse;
import hei.school.dto.StartExerciseResponse;
import hei.school.model.Exercise;
import hei.school.model.ExerciseRow;
import hei.school.model.ExerciseStart;
import hei.school.repository.ExerciseRepository;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    public java.util.List<Exercise> listExercises() {
        return exerciseRepository.findAll();
    }

    public Exercise getExerciseOrNull(long id) {
        return exerciseRepository.findById(id).orElse(null);
    }

    public static class CreateExerciseResult {
        public final boolean ok;
        public final String error;
        public final Object body;
        public final int statusCode;

        private CreateExerciseResult(boolean ok, String error, Object body, int statusCode) {
            this.ok = ok;
            this.error = error;
            this.body = body;
            this.statusCode = statusCode;
        }

        public static CreateExerciseResult badRequest(String error) {
            return new CreateExerciseResult(false, error, null, 400);
        }

        public static CreateExerciseResult created(Object body) {
            return new CreateExerciseResult(true, null, body, 201);
        }
    }

    public CreateExerciseResult createExercise(Map<String, Object> body) {
        String title = (String) body.get("title");
        if (title == null || title.trim().isEmpty()) {
            return CreateExerciseResult.badRequest("Le titre est obligatoire");
        }
        if (body.get("deadline") == null && body.get("durationMinutes") == null) {
            return CreateExerciseResult.badRequest("Il faut une échéance (format AAAA-MM-JJ), une durée en minutes, ou les deux");
        }
        LocalDate deadline = null;
        if (body.get("deadline") != null) {
            try {
                deadline = LocalDate.parse((String) body.get("deadline"));
            } catch (Exception ex) {
                return CreateExerciseResult.badRequest("L'échéance doit être au format AAAA-MM-JJ");
            }
            if (deadline.isBefore(LocalDate.now())) {
                return CreateExerciseResult.badRequest("L'échéance doit être dans le futur");
            }
        }
        Integer durationMinutes = null;
        if (body.get("durationMinutes") != null) {
            durationMinutes = ((Number) body.get("durationMinutes")).intValue();
            if (durationMinutes <= 0) {
                return CreateExerciseResult.badRequest("La durée doit être positive");
            }
        }
        double maxPoints = 20;
        if (body.get("maxPoints") != null) {
            maxPoints = ((Number) body.get("maxPoints")).doubleValue();
        }
        if (maxPoints <= 0) {
            return CreateExerciseResult.badRequest("Le barème doit être positif");
        }
        long teacherId = 1;
        if (body.get("teacherId") != null) {
            teacherId = ((Number) body.get("teacherId")).longValue();
        }

        exerciseRepository.insertExercise(teacherId, title, (String) body.get("description"), maxPoints,
                deadline == null ? null : Date.valueOf(deadline), durationMinutes);
        Long id = exerciseRepository.findMaxExerciseId();

        CreatedExerciseResponse response = new CreatedExerciseResponse(id, title, maxPoints, deadline, durationMinutes);
        System.out.println("Nouvel exercice créé : " + title + " (id " + id + ")");
        return CreateExerciseResult.created(response);
    }

    public static class StartResult {
        public final boolean ok;
        public final String error;
        public final int statusCode;
        public final Object body;

        private StartResult(boolean ok, String error, int statusCode, Object body) {
            this.ok = ok;
            this.error = error;
            this.statusCode = statusCode;
            this.body = body;
        }

        public static StartResult error(int statusCode, String error) {
            return new StartResult(false, error, statusCode, null);
        }

        public static StartResult ok(int statusCode, Object body) {
            return new StartResult(true, null, statusCode, body);
        }
    }

    public StartResult startExercise(long exerciseId, Map<String, Object> request) {
        if (request.get("studentId") == null) {
            return StartResult.error(400, "studentId est obligatoire");
        }
        long studentId = ((Number) request.get("studentId")).longValue();
        ExerciseRow exercise = exerciseRepository.findRowById(exerciseId).orElse(null);
        if (exercise == null) {
            return StartResult.error(404, "Exercice introuvable");
        }
        Integer duration = exercise.durationMinutes();
        if (duration == null) {
            return StartResult.error(400, "Cet exercice n'est pas minuté");
        }
        if (!exerciseRepository.studentExists(studentId)) {
            return StartResult.error(404, "Étudiant introuvable");
        }
        ExerciseStart started = exerciseRepository.findStart(exerciseId, studentId).orElse(null);
        LocalDateTime startedAt;
        int status;
        if (started == null) {
            startedAt = LocalDateTime.now();
            exerciseRepository.insertStart(exerciseId, studentId, startedAt);
            status = 201;
        } else {
            startedAt = started.startedAt();
            status = 200;
        }
        StartExerciseResponse response = new StartExerciseResponse(
                exerciseId, studentId, startedAt, duration, startedAt.plusMinutes(duration));
        return StartResult.ok(status, response);
    }
}
