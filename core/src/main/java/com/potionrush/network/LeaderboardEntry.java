package com.potionrush.network;

public class LeaderboardEntry {
    private final int rank;
    private final String username;
    private final int highestDay;
    private final int highestDayCoins;

    public LeaderboardEntry(int rank, String username, int highestDay, int highestDayCoins) {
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
