package com.potionrush.backend.controller;

import com.potionrush.backend.dto.ClearProgressRequest;
import com.potionrush.backend.dto.PlayerResponse;
import com.potionrush.backend.dto.SaveProgressRequest;
import com.potionrush.backend.service.PlayerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@CrossOrigin(origins = "*")
public class ProgressController {

    private final PlayerService playerService;

    public ProgressController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<PlayerResponse> getProgress(@PathVariable String username) {
        return ResponseEntity.ok(playerService.getPlayerProgress(username));
    }

    @PostMapping("/save")
    public ResponseEntity<PlayerResponse> saveProgress(@RequestBody SaveProgressRequest request) {
        return ResponseEntity.ok(playerService.saveCompletedDayProgress(request));
    }

    @PostMapping("/clear")
    public ResponseEntity<PlayerResponse> clearProgress(@RequestBody ClearProgressRequest request) {
        String username = request == null ? null : request.getUsername();
        return ResponseEntity.ok(playerService.clearSavedProgress(username));
    }
}
