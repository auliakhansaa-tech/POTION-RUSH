package com.potionrush.backend.dto;

public class SaveProgressRequest {
    private String username;
    private int completedDay;
    private int dayCoins;
    private int totalCoins;
    private int reputation;

    public SaveProgressRequest() {
    }

    public SaveProgressRequest(
        String username,
        int completedDay,
        int dayCoins,
        int totalCoins,
        int reputation
    ) {
        this.username = username;
        this.completedDay = completedDay;
        this.dayCoins = dayCoins;
        this.totalCoins = totalCoins;
        this.reputation = reputation;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getCompletedDay() {
        return completedDay;
    }

    public void setCompletedDay(int completedDay) {
        this.completedDay = completedDay;
    }

    public int getDayCoins() {
        return dayCoins;
    }

    public void setDayCoins(int dayCoins) {
        this.dayCoins = dayCoins;
    }

    public int getTotalCoins() {
        return totalCoins;
    }

    public void setTotalCoins(int totalCoins) {
        this.totalCoins = totalCoins;
    }

    public int getReputation() {
        return reputation;
    }

    public void setReputation(int reputation) {
        this.reputation = reputation;
    }
}
