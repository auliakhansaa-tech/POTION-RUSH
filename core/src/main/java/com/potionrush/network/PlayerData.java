package com.potionrush.network;

public class PlayerData {
    private final String username;
    private final int savedDay;
    private final int savedTotalCoins;
    private final int savedReputation;
    private final boolean hasSavedGame;
    private final int highestDay;
    private final int highestDayCoins;

    public PlayerData(
        String username,
        int savedDay,
        int savedTotalCoins,
        int savedReputation,
        boolean hasSavedGame,
        int highestDay,
        int highestDayCoins
    ) {
        this.username = username;
        this.savedDay = savedDay;
        this.savedTotalCoins = savedTotalCoins;
        this.savedReputation = savedReputation;
        this.hasSavedGame = hasSavedGame;
        this.highestDay = highestDay;
        this.highestDayCoins = highestDayCoins;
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

    public boolean hasSavedGame() {
        return hasSavedGame;
    }

    public int getHighestDay() {
        return highestDay;
    }

    public int getHighestDayCoins() {
        return highestDayCoins;
    }
}
