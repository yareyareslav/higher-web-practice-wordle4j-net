package ru.yandex.practicum.model;

/**
 * Модель данных статистики игрока для отправки на сервер
 */
public class PlayerStats {
    
    private String nickname;
    private int attempts;          // Количество попыток до победы
    private boolean usedHints;     // Использовались ли подсказки
    private long gameTimeMillis;   // Время игры в миллисекундах
    private int totalWins;         // Общее количество побед (для рейтинга)
    
    public PlayerStats() {
    }
    
    public PlayerStats(String nickname, int attempts, boolean usedHints, long gameTimeMillis) {
        this.nickname = nickname;
        this.attempts = attempts;
        this.usedHints = usedHints;
        this.gameTimeMillis = gameTimeMillis;
        this.totalWins = 1;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public int getAttempts() {
        return attempts;
    }
    
    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }
    
    public boolean isUsedHints() {
        return usedHints;
    }
    
    public void setUsedHints(boolean usedHints) {
        this.usedHints = usedHints;
    }
    
    public long getGameTimeMillis() {
        return gameTimeMillis;
    }
    
    public void setGameTimeMillis(long gameTimeMillis) {
        this.gameTimeMillis = gameTimeMillis;
    }
    
    public int getTotalWins() {
        return totalWins;
    }
    
    public void setTotalWins(int totalWins) {
        this.totalWins = totalWins;
    }

    public void addWin(int attempts, boolean usedHints, long gameTimeMillis) {
        this.totalWins++;
        // Обновляем последнюю игру
        this.attempts = attempts;
        this.usedHints = usedHints;
        this.gameTimeMillis = gameTimeMillis;
    }
    
    @Override
    public String toString() {
        return String.format("%s: %d побед (последняя: %d попыток, %s подсказки, %.1f сек)",
                nickname, totalWins, attempts, usedHints ? "с" : "без",
                gameTimeMillis / 1000.0);
    }
}
