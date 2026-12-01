package com.potionrush.backend.controller;

import com.potionrush.backend.dto.LeaderboardEntryResponse;
import com.potionrush.backend.service.PlayerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@CrossOrigin(origins = "*")
public class LeaderboardController {

    private final PlayerService playerService;

    public LeaderboardController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public ResponseEntity<List<LeaderboardEntryResponse>> getLeaderboard(
        @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(playerService.getLeaderboard(limit));
    }
}
