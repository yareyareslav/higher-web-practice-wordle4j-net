package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.*;

import java.io.PrintWriter;
import java.util.*;

/**
 * Класс игры Wordle.
 * Хранит состояние игры и управляет игровым процессом.
 */
public class WordleGame {

    public static final int MAX_ATTEMPTS = 6;

    private final String answer;
    private int remainingAttempts;
    private final WordleDictionary dictionary;
    private final PrintWriter log;

    private final List<Map.Entry<String, String>> attempts;
    private final Set<String> usedWords;

    private boolean gameOver;
    private boolean won;
    private boolean usedHints;

    private final long startTime;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this.dictionary = dictionary;
        this.log = log;
        this.answer = dictionary.getRandomWord();
        this.remainingAttempts = MAX_ATTEMPTS;
        this.attempts = new ArrayList<>();
        this.usedWords = new HashSet<>();
        this.gameOver = false;
        this.won = false;
        this.usedHints = false;
        this.startTime = System.currentTimeMillis();
        
        log.println("Игра начата. Загаданное слово: " + answer);
        log.flush();
    }

    public WordleGame(WordleDictionary dictionary, String answer, PrintWriter log) {
        this.dictionary = dictionary;
        this.log = log;
        this.answer = WordleDictionary.normalizeWord(answer);
        this.remainingAttempts = MAX_ATTEMPTS;
        this.attempts = new ArrayList<>();
        this.usedWords = new HashSet<>();
        this.gameOver = false;
        this.won = false;
        this.usedHints = false;
        this.startTime = System.currentTimeMillis();
        
        log.println("Игра начата (тестовый режим). Загаданное слово: " + this.answer);
        log.flush();
    }

    public String makeGuess(String guess) throws WordleException {
        if (gameOver) {
            throw new IllegalStateException("Игра уже завершена");
        }
        
        String normalized = WordleDictionary.normalizeWord(guess);

        dictionary.validateWord(normalized);

        if (usedWords.contains(normalized)) {
            throw new InvalidWordException(guess, "Слово '" + guess + "' уже использовалось");
        }

        remainingAttempts--;
        usedWords.add(normalized);

        String hint = WordleDictionary.computeHint(normalized, answer);
        attempts.add(new AbstractMap.SimpleEntry<>(normalized, hint));
        
        log.println("Попытка " + (MAX_ATTEMPTS - remainingAttempts) + "/" + MAX_ATTEMPTS + 
                   ": " + normalized + " -> " + hint);
        log.flush();

        if (WordleDictionary.isWinningHint(hint)) {
            gameOver = true;
            won = true;
            log.println("Победа! Слово угадано за " + (MAX_ATTEMPTS - remainingAttempts) + " попыток.");
            log.flush();
        } else if (remainingAttempts == 0) {
            gameOver = true;
            log.println("Поражение. Загаданное слово: " + answer);
            log.flush();
        }
        
        return hint;
    }

    public String getHint() throws NoHintsAvailableException {
        if (gameOver) {
            throw new IllegalStateException("Игра уже завершена");
        }
        
        usedHints = true;

        List<String> possibleWords = dictionary.filterWords(attempts, usedWords);
        
        log.println("Запрошена подсказка. Доступно вариантов: " + possibleWords.size());
        log.flush();
        
        if (possibleWords.isEmpty()) {
            log.println("ОШИБКА: Нет подходящих слов для подсказки!");
            log.flush();
            throw new NoHintsAvailableException();
        }

        Random random = new Random();
        String hint = possibleWords.get(random.nextInt(possibleWords.size()));
        
        log.println("Подсказка: " + hint);
        log.flush();
        
        return hint;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isWon() {
        return won;
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }

    public int getUsedAttempts() {
        return MAX_ATTEMPTS - remainingAttempts;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isUsedHints() {
        return usedHints;
    }

    public long getGameTimeMillis() {
        return System.currentTimeMillis() - startTime;
    }

    public List<Map.Entry<String, String>> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }

    public WordleDictionary getDictionary() {
        return dictionary;
    }
}
