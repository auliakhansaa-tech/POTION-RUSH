package com.potionrush.backend.dto;

import com.potionrush.backend.model.Player;

import java.util.UUID;

public class PlayerResponse {
    private UUID id;
    private String username;
    private int savedDay;
    private int savedTotalCoins;
    private int savedReputation;
    private boolean hasSavedGame;
    private int highestDay;
    private int highestDayCoins;
    private String message;

    public PlayerResponse() {
    }

    public static PlayerResponse from(Player player, String message) {
        PlayerResponse response = new PlayerResponse();
        response.id = player.getId();
        response.username = player.getUsername();
        response.savedDay = player.getSavedDay();
        response.savedTotalCoins = player.getSavedTotalCoins();
        response.savedReputation = player.getSavedReputation();
        response.hasSavedGame = player.isHasSavedGame();
        response.highestDay = player.getHighestDay();
        response.highestDayCoins = player.getHighestDayCoins();
        response.message = message;
        return response;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public int getSavedDay() {
        return savedDay;
    }

    public int getSavedTotalCoins() {
        return savedTotalCoins;
    }

    public int getSavedReputation() {
        return savedReputation;
    }

    public boolean isHasSavedGame() {
        return hasSavedGame;
    }

    public int getHighestDay() {
        return highestDay;
    }

    public int getHighestDayCoins() {
        return highestDayCoins;
    }

    public String getMessage() {
        return message;
    }
}
