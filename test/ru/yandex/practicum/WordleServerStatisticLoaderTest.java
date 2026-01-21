package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.model.LeaderboardEntry;
import ru.yandex.practicum.model.LeaderboardResponse;
import ru.yandex.practicum.model.PlayerStats;

import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса WordleServerStatisticLoader
 */
class WordleServerStatisticLoaderTest {

    private static PrintWriter log;
    private WordleServerStatisticLoader loader;
    
    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }
    
    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        System.setProperty("user.dir", tempDir.toString());
        loader = new WordleServerStatisticLoader(log, "wordle_stats_test.json");
        loader.clearAllStats();
    }
    
    @Test
    void testAddGameResult() {
        PlayerStats stats = new PlayerStats("player1", 3, false, 5000);
        loader.addGameResult(stats);
        
        WordleServerStatisticLoader.PlayerStatsAggregated aggregated = loader.getPlayerStats("player1");
        assertNotNull(aggregated);
        assertEquals("player1", aggregated.getNickname());
        assertEquals(1, aggregated.getTotalWins());
    }
    
    @Test
    void testAddMultipleGamesForSamePlayer() {
        PlayerStats stats1 = new PlayerStats("player1", 3, false, 5000);
        PlayerStats stats2 = new PlayerStats("player1", 4, true, 7000);
        
        loader.addGameResult(stats1);
        loader.addGameResult(stats2);
        
        WordleServerStatisticLoader.PlayerStatsAggregated aggregated = loader.getPlayerStats("player1");
        assertNotNull(aggregated);
        assertEquals(2, aggregated.getTotalWins());
        assertEquals(3.5, aggregated.getAvgAttempts(), 0.01);
        assertEquals(1, aggregated.getGamesWithoutHints()); // Только первая игра без подсказок
    }
    
    @Test
    void testGetLeaderboard_Empty() {
        LeaderboardResponse response = loader.getLeaderboard(null);
        
        assertNotNull(response);
        assertNotNull(response.getTop10());
        assertTrue(response.getTop10().isEmpty());
    }
    
    @Test
    void testGetLeaderboard_SinglePlayer() {
        PlayerStats stats = new PlayerStats("player1", 3, false, 5000);
        loader.addGameResult(stats);
        
        LeaderboardResponse response = loader.getLeaderboard("player1");
        
        assertNotNull(response);
        assertEquals(1, response.getTop10().size());
        
        LeaderboardEntry entry = response.getTop10().get(0);
        assertEquals(1, entry.getRank());
        assertEquals("player1", entry.getNickname());
        assertEquals(1, entry.getTotalWins());
    }
    
    @Test
    void testGetLeaderboard_SortedByWins() {
        loader.addGameResult(new PlayerStats("player1", 3, false, 5000));
        
        loader.addGameResult(new PlayerStats("player2", 4, false, 6000));
        loader.addGameResult(new PlayerStats("player2", 3, false, 5000));
        loader.addGameResult(new PlayerStats("player2", 5, false, 8000));
        
        loader.addGameResult(new PlayerStats("player3", 2, false, 4000));
        loader.addGameResult(new PlayerStats("player3", 3, false, 5000));
        
        LeaderboardResponse response = loader.getLeaderboard(null);
        
        List<LeaderboardEntry> top = response.getTop10();
        assertEquals(3, top.size());

        assertEquals("player2", top.get(0).getNickname());
        assertEquals(3, top.get(0).getTotalWins());

        assertEquals("player3", top.get(1).getNickname());
        assertEquals(2, top.get(1).getTotalWins());

        assertEquals("player1", top.get(2).getNickname());
        assertEquals(1, top.get(2).getTotalWins());
    }
    
    @Test
    void testGetLeaderboard_Top10Limit() {
        for (int i = 1; i <= 15; i++) {
            PlayerStats stats = new PlayerStats("player" + i, 3, false, 5000);
            for (int j = 0; j < i; j++) {
                loader.addGameResult(new PlayerStats("player" + i, 3, false, 5000));
            }
        }
        
        LeaderboardResponse response = loader.getLeaderboard(null);

        assertEquals(10, response.getTop10().size());

        assertEquals("player15", response.getTop10().get(0).getNickname());
    }
    
    @Test
    void testGetLeaderboard_PlayerOutsideTop10() {
        // Добавляем 12 игроков
        for (int i = 12; i >= 1; i--) {
            for (int j = 0; j < i; j++) {
                loader.addGameResult(new PlayerStats("player" + i, 3, false, 5000));
            }
        }

        LeaderboardResponse response = loader.getLeaderboard("player1");
        
        assertEquals(10, response.getTop10().size());

        assertNotNull(response.getPlayerEntry());
        assertEquals("player1", response.getPlayerEntry().getNickname());
        assertEquals(12, response.getPlayerEntry().getRank());
    }
    
    @Test
    void testGetPlayersCount() {
        assertEquals(0, loader.getPlayersCount());
        
        loader.addGameResult(new PlayerStats("player1", 3, false, 5000));
        assertEquals(1, loader.getPlayersCount());
        
        loader.addGameResult(new PlayerStats("player2", 4, false, 6000));
        assertEquals(2, loader.getPlayersCount());

        loader.addGameResult(new PlayerStats("player1", 3, false, 5000));
        assertEquals(2, loader.getPlayersCount());
    }
    
    @Test
    void testAggregatedStats() {
        loader.addGameResult(new PlayerStats("player1", 3, false, 5000));
        loader.addGameResult(new PlayerStats("player1", 5, true, 10000));
        loader.addGameResult(new PlayerStats("player1", 4, false, 7000));
        
        WordleServerStatisticLoader.PlayerStatsAggregated stats = loader.getPlayerStats("player1");
        
        assertEquals(3, stats.getTotalWins());
        assertEquals(4.0, stats.getAvgAttempts(), 0.01);
        assertEquals(2, stats.getGamesWithoutHints());
        assertEquals(22000, stats.getTotalGameTime());
    }
    
    @Test
    void testSortByAvgAttemptsWhenWinsEqual() {
        PlayerStats playerTest1 = new PlayerStats("playerTest1", 5, false, 5000);
        PlayerStats playerTest2 = new PlayerStats("playerTest2", 2, false, 5000);
        PlayerStats playerTest3 = new PlayerStats("playerTest3", 3, false, 5000);

        loader.addGameResult(playerTest1);
        loader.addGameResult(playerTest2);
        loader.addGameResult(playerTest3);
        
        LeaderboardResponse response = loader.getLeaderboard(null);
        List<LeaderboardEntry> top = response.getTop10();

        assertEquals(playerTest2.getNickname(), top.get(0).getNickname()); // 2 попытки
        assertEquals(playerTest3.getNickname(), top.get(1).getNickname()); // 3 попытки
        assertEquals(playerTest1.getNickname(), top.get(2).getNickname()); // 5 попыток
    }
}
