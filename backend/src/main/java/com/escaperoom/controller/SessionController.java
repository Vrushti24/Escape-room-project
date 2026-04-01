package com.escaperoom.controller;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.model.Session;
import com.escaperoom.service.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    /** Start a new game session */
    @PostMapping("/start")
    public ResponseEntity<Session> startSession(@RequestBody StartSessionRequest request) {
        Session session = sessionService.startSession(request.roomId(), request.difficulty());
        return ResponseEntity.ok(session);
    }

    /** Get session details */
    @GetMapping("/{id}")
    public ResponseEntity<Session> getSession(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    /** Player submits an answer */
    @PostMapping("/{id}/answer")
    public ResponseEntity<Map<String, Object>> submitAnswer(
            @PathVariable Long id,
            @RequestBody AnswerRequest request) {
        boolean correct = sessionService.submitAnswer(id, request.puzzleId(), request.answer());
        return ResponseEntity.ok(Map.of(
                "correct", correct,
                "message", correct ? "Correct! Well done." : "Wrong answer, try again."
        ));
    }

    /** GM sends a hint */
    @PostMapping("/{id}/hint")
    public ResponseEntity<Void> sendHint(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        sessionService.sendHint(id, body.get("hint"));
        return ResponseEntity.ok().build();
    }

    /** GM pauses the session */
    @PostMapping("/{id}/pause")
    public ResponseEntity<Session> pause(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.pauseSession(id));
    }

    /** GM resumes the session */
    @PostMapping("/{id}/resume")
    public ResponseEntity<Session> resume(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.resumeSession(id));
    }

    /** GM changes difficulty mid-session (Strategy pattern) */
    @PostMapping("/{id}/difficulty")
    public ResponseEntity<Session> changeDifficulty(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        DifficultyLevel level = DifficultyLevel.valueOf(body.get("difficulty").toUpperCase());
        return ResponseEntity.ok(sessionService.changeDifficulty(id, level));
    }

    /** GM fetches the event log */
    @GetMapping("/gm/events")
    public ResponseEntity<List<String>> getGMEvents() {
        return ResponseEntity.ok(sessionService.getGMEventLog());
    }

    /** Player polls for notifications */
    @GetMapping("/{id}/notifications")
    public ResponseEntity<List<String>> getPlayerNotifications(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getPlayerNotifications());
    }

    public record StartSessionRequest(Long roomId, DifficultyLevel difficulty) {}
    public record AnswerRequest(Long puzzleId, String answer) {}
}
