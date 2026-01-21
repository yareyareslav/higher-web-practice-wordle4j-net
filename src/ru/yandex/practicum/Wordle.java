package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ru.yandex.practicum.exceptions.*;
import ru.yandex.practicum.model.LeaderboardEntry;
import ru.yandex.practicum.model.LeaderboardResponse;
import ru.yandex.practicum.model.PlayerStats;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Главный класс игры Wordle.
 * Управляет игровым циклом и взаимодействием с пользователем.
 */
public class Wordle {

    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "wordle.log";
    private static final String SERVER_URL = "http://localhost:8080";
    
    private final WordleGame game;
    private final Scanner scanner;
    private final PrintWriter log;
    private final Gson gson;

    public Wordle(WordleGame game, Scanner scanner, PrintWriter log) {
        this.game = game;
        this.scanner = scanner;
        this.log = log;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void run() {
        printWelcome();
        
        while (!game.isGameOver()) {
            System.out.printf("%nПопытка %d/%d. Введите слово (или Enter для подсказки): ",
                    game.getUsedAttempts() + 1, WordleGame.MAX_ATTEMPTS);
            
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                handleHintRequest();
                continue;
            }

            handleGuess(input);
        }
        
        printGameResult();

        if (game.isWon()) {
            handleVictory();
        }
    }

    private void printWelcome() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║           WORDLE - Игра в слова          ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║ Угадайте слово из 5 букв за 6 попыток!   ║");
        System.out.println("║                                          ║");
        System.out.println("║ Подсказки:                               ║");
        System.out.println("║   + буква на правильной позиции          ║");
        System.out.println("║   ^ буква есть, но не на месте           ║");
        System.out.println("║   - буквы нет в слове                    ║");
        System.out.println("║                                          ║");
        System.out.println("║ Нажмите Enter для подсказки компьютера   ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void handleHintRequest() {
        try {
            String hint = game.getHint();
            System.out.println("Подсказка: " + hint);
        } catch (NoHintsAvailableException e) {
            System.out.println("К сожалению, подсказка недоступна.");
        }
    }

    private void handleGuess(String input) {
        try {
            String hint = game.makeGuess(input);

            System.out.println(WordleDictionary.normalizeWord(input));
            System.out.println(hint);
            
        } catch (WordleException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void printGameResult() {
        System.out.println();
        System.out.println("════════════════════════════════════════════");
        
        if (game.isWon()) {
            System.out.println("🎉 ПОБЕДА! Вы угадали слово за " + game.getUsedAttempts() + " попыток!");
            if (game.isUsedHints()) {
                System.out.println("(с использованием подсказок)");
            }
        } else {
            System.out.println("😔 ПОРАЖЕНИЕ! Загаданное слово: " + game.getAnswer());
        }
        
        System.out.println("════════════════════════════════════════════");
    }

    private void handleVictory() {
        System.out.println();
        System.out.print("Введите ваш никнейм для таблицы лидеров (или Enter для пропуска): ");
        String nickname = scanner.nextLine().trim();
        
        if (nickname.isEmpty()) {
            System.out.println("Статистика не отправлена.");
            return;
        }

        PlayerStats stats = new PlayerStats(
                nickname,
                game.getUsedAttempts(),
                game.isUsedHints(),
                game.getGameTimeMillis()
        );

        if (sendStats(stats)) {
            System.out.println("Статистика успешно отправлена!");

            fetchAndPrintLeaderboard(nickname);
        } else {
            System.out.println("Не удалось отправить статистику. Возможно, сервер недоступен.");
        }
    }

    private boolean sendStats(PlayerStats stats) {
        try {
            URL url = new URL(SERVER_URL + "/api/stats");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            
            String json = gson.toJson(stats);
            log.println("Отправка статистики: " + json);
            log.flush();
            
            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            
            int responseCode = conn.getResponseCode();
            log.println("Ответ сервера: " + responseCode);
            log.flush();
            
            return responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED;
            
        } catch (IOException e) {
            log.println("Ошибка отправки статистики: " + e.getMessage());
            log.flush();
            return false;
        }
    }

    private void fetchAndPrintLeaderboard(String nickname) {
        try {
            URL url = new URL(SERVER_URL + "/api/leaderboard?nickname=" + nickname);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    
                    LeaderboardResponse leaderboard = gson.fromJson(response.toString(), LeaderboardResponse.class);
                    printLeaderboard(leaderboard);
                }
            }
            
        } catch (IOException e) {
            log.println("Ошибка получения рейтинга: " + e.getMessage());
            log.flush();
        }
    }

    private void printLeaderboard(LeaderboardResponse response) {
        System.out.println();
        System.out.println("═══════════ ТАБЛИЦА ЛИДЕРОВ ════════════");
        
        if (response.getTop10() != null) {
            for (LeaderboardEntry entry : response.getTop10()) {
                System.out.println(entry);
            }
        }

        if (response.getPlayerEntry() != null && response.getPlayerEntry().getRank() > 10) {
            System.out.println("...");
            System.out.println(response.getPlayerEntry());
        }
        
        System.out.println("════════════════════════════════════════");
    }

    public static void main(String[] args) {
        PrintWriter log = null;
        
        try {
            log = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(LOG_FILE), StandardCharsets.UTF_8), true);
            
            log.println("═══════════════════════════════════════════");
            log.println("Запуск игры Wordle: " + new java.util.Date());
            log.println("═══════════════════════════════════════════");

            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.loadFromFile(DICTIONARY_FILE);

            WordleGame game = new WordleGame(dictionary, log);

            Scanner scanner = new Scanner(System.in);

            Wordle wordle = new Wordle(game, scanner, log);
            wordle.run();
            
        } catch (DictionaryLoadException e) {
            System.err.println("Ошибка загрузки словаря: " + e.getMessage());
            if (log != null) {
                log.println("КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
                e.printStackTrace(log);
            }
        } catch (EmptyDictionaryException e) {
            System.err.println("Словарь пуст: " + e.getMessage());
            if (log != null) {
                log.println("КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
                e.printStackTrace(log);
            }
        } catch (RuntimeException | FileNotFoundException e) {
            System.err.println("Внутренняя ошибка программы. Подробности в лог-файле.");
            if (log != null) {
                log.println("КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
                e.printStackTrace(log);
            }
        } finally {
            if (log != null) {
                log.println("Завершение работы.");
                log.close();
            }
        }
    }
}
