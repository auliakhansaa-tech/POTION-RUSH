package com.potionrush.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "player_id")
    private UUID id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    // Active saved progress (untuk tombol Continue)
    @Column(name = "saved_day", nullable = false)
    private int savedDay = 1;

    @Column(name = "saved_total_coins", nullable = false)
    private int savedTotalCoins = 0;

    @Column(name = "saved_reputation", nullable = false)
    private int savedReputation = 5;

    @Column(name = "has_saved_game", nullable = false)
    private boolean hasSavedGame = false;

    // Best completed day record (untuk Leaderboard)
    @Column(name = "highest_day", nullable = false)
    private int highestDay = 0;

    @Column(name = "highest_day_coins", nullable = false)
    private int highestDayCoins = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Player() {
    }

    public Player(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public int getSavedDay() {
        return savedDay;
    }

    public void setSavedDay(int savedDay) {
        this.savedDay = savedDay;
    }

    public int getSavedTotalCoins() {
        return savedTotalCoins;
    }

    public void setSavedTotalCoins(int savedTotalCoins) {
        this.savedTotalCoins = savedTotalCoins;
    }

    public int getSavedReputation() {
        return savedReputation;
    }

    public void setSavedReputation(int savedReputation) {
        this.savedReputation = savedReputation;
    }

    public boolean isHasSavedGame() {
        return hasSavedGame;
    }

    public void setHasSavedGame(boolean hasSavedGame) {
        this.hasSavedGame = hasSavedGame;
    }

    public int getHighestDay() {
        return highestDay;
    }

    public void setHighestDay(int highestDay) {
        this.highestDay = highestDay;
    }

    public int getHighestDayCoins() {
        return highestDayCoins;
    }

    public void setHighestDayCoins(int highestDayCoins) {
        this.highestDayCoins = highestDayCoins;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
