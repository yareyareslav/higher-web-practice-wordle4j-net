package ru.yandex.practicum.model;

import java.util.List;

/**
 * Ответ сервера с таблицей лидеров
 */
public class LeaderboardResponse {
    
    private List<LeaderboardEntry> top10;
    private LeaderboardEntry playerEntry; // Позиция текущего игрока, если не в топ-10
    
    public LeaderboardResponse() {
    }
    
    public LeaderboardResponse(List<LeaderboardEntry> top10, LeaderboardEntry playerEntry) {
        this.top10 = top10;
        this.playerEntry = playerEntry;
    }
    
    public List<LeaderboardEntry> getTop10() {
        return top10;
    }
    
    public void setTop10(List<LeaderboardEntry> top10) {
        this.top10 = top10;
    }
    
    public LeaderboardEntry getPlayerEntry() {
        return playerEntry;
    }
    
    public void setPlayerEntry(LeaderboardEntry playerEntry) {
        this.playerEntry = playerEntry;
    }
}
