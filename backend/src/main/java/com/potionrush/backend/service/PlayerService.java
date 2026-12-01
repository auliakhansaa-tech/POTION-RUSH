package com.potionrush.backend.service;

import com.potionrush.backend.dto.AuthRequest;
import com.potionrush.backend.dto.LeaderboardEntryResponse;
import com.potionrush.backend.dto.PlayerResponse;
import com.potionrush.backend.dto.SaveProgressRequest;
import com.potionrush.backend.exception.ApiException;
import com.potionrush.backend.model.Player;
import com.potionrush.backend.repository.PlayerRepository;
import com.potionrush.backend.util.PasswordHasher;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlayerService {

    public static final int MIN_CREDENTIAL_LENGTH = 4;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MAX_PASSWORD_LENGTH = 100;

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public PlayerResponse register(AuthRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        validateCredential("Username", request.getUsername(), MAX_USERNAME_LENGTH);
        validateCredential("Password", request.getPassword(), MAX_PASSWORD_LENGTH);

        if (playerRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists.");
        }

        String hashed = PasswordHasher.hash(request.getPassword());
        Player player = new Player(request.getUsername(), hashed);
        Player saved = playerRepository.save(player);

        return PlayerResponse.from(saved, "Registration successful.");
    }

    @Transactional(readOnly = true)
    public PlayerResponse login(AuthRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        validateCredential("Username", request.getUsername(), MAX_USERNAME_LENGTH);
        validateCredential("Password", request.getPassword(), MAX_PASSWORD_LENGTH);

        Player player = playerRepository.findByUsernameIgnoreCase(request.getUsername())
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password."));

        if (!PasswordHasher.verify(request.getPassword(), player.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }

        return PlayerResponse.from(player, "Login successful.");
    }

    @Transactional
    public PlayerResponse saveCompletedDayProgress(SaveProgressRequest request) {
        if (request == null || request.getUsername() == null || request.getUsername().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username is required.");
        }
        if (request.getCompletedDay() < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "completedDay must be at least 1.");
        }
        if (request.getDayCoins() < 0 || request.getTotalCoins() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Coins cannot be negative.");
        }
        if (request.getReputation() < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Reputation must be at least 1.");
        }

        Player player = findPlayerOrThrow(request.getUsername());

        // Auto-save progress untuk melanjutkan di hari berikutnya saat login ulang
        player.setSavedDay(request.getCompletedDay() + 1);
        player.setSavedTotalCoins(request.getTotalCoins());
        player.setSavedReputation(request.getReputation());
        player.setHasSavedGame(true);

        // Update rekor leaderboard (hanya hari yang berhasil diselesaikan)
        int completedDay = request.getCompletedDay();
        int dayCoins = request.getDayCoins();

        if (completedDay > player.getHighestDay()) {
            player.setHighestDay(completedDay);
            player.setHighestDayCoins(dayCoins);
        } else if (completedDay == player.getHighestDay() && dayCoins > player.getHighestDayCoins()) {
            player.setHighestDayCoins(dayCoins);
        }

        Player saved = playerRepository.save(player);
        return PlayerResponse.from(saved, "Progress saved.");
    }

    @Transactional
    public PlayerResponse clearSavedProgress(String username) {
        if (username == null || username.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username is required.");
        }

        Player player = findPlayerOrThrow(username);
        player.setSavedDay(1);
        player.setSavedTotalCoins(0);
        player.setSavedReputation(5);
        player.setHasSavedGame(false);

        Player saved = playerRepository.save(player);
        return PlayerResponse.from(saved, "Active saved progress cleared.");
    }

    @Transactional(readOnly = true)
    public PlayerResponse getPlayerProgress(String username) {
        Player player = findPlayerOrThrow(username);
        return PlayerResponse.from(player, "OK");
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntryResponse> getLeaderboard(int limit) {
        int clampedLimit = Math.max(1, Math.min(limit, 100));
        List<Player> topPlayers = playerRepository
            .findByHighestDayGreaterThanOrderByHighestDayDescHighestDayCoinsDescUsernameAsc(
                0,
                PageRequest.of(0, clampedLimit)
            );

        List<LeaderboardEntryResponse> entries = new ArrayList<>();
        for (int i = 0; i < topPlayers.size(); i++) {
            Player player = topPlayers.get(i);
            entries.add(new LeaderboardEntryResponse(
                i + 1,
                player.getUsername(),
                player.getHighestDay(),
                player.getHighestDayCoins()
            ));
        }
        return entries;
    }

    private Player findPlayerOrThrow(String username) {
        return playerRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Player not found."));
    }

    private void validateCredential(String fieldName, String value, int maxLength) {
        if (value == null || value.length() < MIN_CREDENTIAL_LENGTH) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                fieldName + " must be at least " + MIN_CREDENTIAL_LENGTH + " characters."
            );
        }
        if (value.length() > maxLength) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                fieldName + " must be at most " + maxLength + " characters."
            );
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot contain spaces."
                );
            }
        }
    }
}
