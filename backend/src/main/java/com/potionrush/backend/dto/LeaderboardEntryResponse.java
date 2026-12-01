package com.potionrush.backend.dto;

public class LeaderboardEntryResponse {
    private int rank;
    private String username;
    private int highestDay;
    private int highestDayCoins;

    public LeaderboardEntryResponse() {
    }

    public LeaderboardEntryResponse(int rank, String username, int highestDay, int highestDayCoins) {
        this.rank = rank;
        this.username = username;
        this.highestDay = highestDay;
        this.highestDayCoins = highestDayCoins;
    }

    public int getRank() {
        return rank;
    }

    public String getUsername() {
        return username;
    }

    public int getHighestDay() {
        return highestDay;
    }

    public int getHighestDayCoins() {
        return highestDayCoins;
    }
}
