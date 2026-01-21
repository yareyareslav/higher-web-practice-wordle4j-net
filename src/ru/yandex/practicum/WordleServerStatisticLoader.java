package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import ru.yandex.practicum.model.LeaderboardEntry;
import ru.yandex.practicum.model.LeaderboardResponse;
import ru.yandex.practicum.model.PlayerStats;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Класс для загрузки и сохранения статистики игроков.
 * Хранит данные в JSON-файле.
 */
public class WordleServerStatisticLoader {

    private static final String DEFAULT_STATS_FILE = "wordle_stats.json";
    
    private final String statsFilePath;
    private final Gson gson;
    private final PrintWriter log;
    private final Map<String, PlayerStatsAggregated> statsMap;

    public static class PlayerStatsAggregated {
        private final String nickname;
        private int totalWins;
        private int totalAttempts;
        private int gamesWithoutHints;
        private long totalGameTime;
        
        public PlayerStatsAggregated(String nickname) {
            this.nickname = nickname;
            this.totalWins = 0;
            this.totalAttempts = 0;
            this.gamesWithoutHints = 0;
            this.totalGameTime = 0;
        }
        
        public void addGame(int attempts, boolean usedHints, long gameTime) {
            this.totalWins++;
            this.totalAttempts += attempts;
            if (!usedHints) {
                this.gamesWithoutHints++;
            }
            this.totalGameTime += gameTime;
        }
        
        public String getNickname() {
            return nickname;
        }
        
        public int getTotalWins() {
            return totalWins;
        }
        
        public double getAvgAttempts() {
            return totalWins > 0 ? (double) totalAttempts / totalWins : 0;
        }
        
        public int getGamesWithoutHints() {
            return gamesWithoutHints;
        }
        
        public long getTotalGameTime() {
            return totalGameTime;
        }
    }

    public WordleServerStatisticLoader(PrintWriter log) {
        this(log, DEFAULT_STATS_FILE);
    }

    public WordleServerStatisticLoader(PrintWriter log, String statsFilePath) {
        this.log = log;
        this.statsFilePath = statsFilePath;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.statsMap = new HashMap<>();
        loadStats();
    }

    private void loadStats() {
        File file = new File(statsFilePath);
        if (!file.exists()) {
            log.println("Файл статистики не найден, создаём новый.");
            log.flush();
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            
            Type type = new TypeToken<Map<String, PlayerStatsAggregated>>(){}.getType();
            Map<String, PlayerStatsAggregated> loaded = gson.fromJson(reader, type);
            
            if (loaded != null) {
                statsMap.putAll(loaded);
                log.println("Загружена статистика для " + statsMap.size() + " игроков.");
            }
            
        } catch (IOException e) {
            log.println("Ошибка загрузки статистики: " + e.getMessage());
        }
        log.flush();
    }

    private void saveStats() {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(statsFilePath), StandardCharsets.UTF_8))) {
            
            gson.toJson(statsMap, writer);
            log.println("Статистика сохранена.");
            
        } catch (IOException e) {
            log.println("Ошибка сохранения статистики: " + e.getMessage());
        }
        log.flush();
    }

    public synchronized void addGameResult(PlayerStats stats) {
        String nickname = stats.getNickname();
        
        PlayerStatsAggregated aggregated = statsMap.get(nickname);
        if (aggregated == null) {
            aggregated = new PlayerStatsAggregated(nickname);
            statsMap.put(nickname, aggregated);
        }
        
        aggregated.addGame(stats.getAttempts(), stats.isUsedHints(), stats.getGameTimeMillis());
        
        log.println("Добавлен результат для игрока " + nickname + 
                   ": " + stats.getAttempts() + " попыток");
        log.flush();
        
        saveStats();
    }

    public synchronized LeaderboardResponse getLeaderboard(String currentNickname) {
        List<PlayerStatsAggregated> sorted = statsMap.values().stream()
                .sorted((a, b) -> {
                    int cmp = Integer.compare(b.getTotalWins(), a.getTotalWins());
                    if (cmp != 0) return cmp;
                    return Double.compare(a.getAvgAttempts(), b.getAvgAttempts());
                })
                .toList();

        List<LeaderboardEntry> top10 = new ArrayList<>();
        LeaderboardEntry playerEntry = null;
        
        for (int i = 0; i < sorted.size(); i++) {
            PlayerStatsAggregated stats = sorted.get(i);
            LeaderboardEntry entry = new LeaderboardEntry(
                    i + 1,
                    stats.getNickname(),
                    stats.getTotalWins(),
                    stats.getAvgAttempts(),
                    stats.getGamesWithoutHints()
            );
            
            if (i < 10) {
                top10.add(entry);
            }
            
            if (stats.getNickname().equals(currentNickname)) {
                playerEntry = entry;
            }
        }
        
        return new LeaderboardResponse(top10, playerEntry);
    }

    public int getPlayersCount() {
        return statsMap.size();
    }

    public PlayerStatsAggregated getPlayerStats(String nickname) {
        return statsMap.get(nickname);
    }

    public synchronized boolean clearPlayerStats(String nickname) {
        PlayerStatsAggregated removed = statsMap.remove(nickname);
        
        if (removed != null) {
            log.println("Статистика игрока " + nickname + " очищена.");
            log.flush();
            saveStats();
            return true;
        } else {
            log.println("Игрок " + nickname + " не найден в статистике.");
            log.flush();
            return false;
        }
    }

    public synchronized void clearAllStats() {
        int count = statsMap.size();
        statsMap.clear();
        log.println("Вся статистика очищена. Удалено записей: " + count);
        log.flush();
        saveStats();
    }
}
