package com.potionrush.backend.controller;

import com.potionrush.backend.dto.AuthRequest;
import com.potionrush.backend.dto.PlayerResponse;
import com.potionrush.backend.service.PlayerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final PlayerService playerService;

    public AuthController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping("/register")
    public ResponseEntity<PlayerResponse> register(@RequestBody AuthRequest request) {
        PlayerResponse response = playerService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<PlayerResponse> login(@RequestBody AuthRequest request) {
        PlayerResponse response = playerService.login(request);
        return ResponseEntity.ok(response);
    }
}
