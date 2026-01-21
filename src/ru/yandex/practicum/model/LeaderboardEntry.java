package ru.yandex.practicum.model;

/**
 * Запись в таблице лидеров
 */
public class LeaderboardEntry {
    
    private int rank;
    private String nickname;
    private int totalWins;
    private double avgAttempts;
    private int gamesWithoutHints;
    
    public LeaderboardEntry() {
    }
    
    public LeaderboardEntry(int rank, String nickname, int totalWins, double avgAttempts, int gamesWithoutHints) {
        this.rank = rank;
        this.nickname = nickname;
        this.totalWins = totalWins;
        this.avgAttempts = avgAttempts;
        this.gamesWithoutHints = gamesWithoutHints;
    }
    
    public int getRank() {
        return rank;
    }
    
    public void setRank(int rank) {
        this.rank = rank;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public int getTotalWins() {
        return totalWins;
    }
    
    public void setTotalWins(int totalWins) {
        this.totalWins = totalWins;
    }
    
    public double getAvgAttempts() {
        return avgAttempts;
    }
    
    public void setAvgAttempts(double avgAttempts) {
        this.avgAttempts = avgAttempts;
    }
    
    public int getGamesWithoutHints() {
        return gamesWithoutHints;
    }
    
    public void setGamesWithoutHints(int gamesWithoutHints) {
        this.gamesWithoutHints = gamesWithoutHints;
    }
    
    @Override
    public String toString() {
        return String.format("#%d %s - %d побед (среднее: %.1f попыток, %d без подсказок)",
                rank, nickname, totalWins, avgAttempts, gamesWithoutHints);
    }
}
