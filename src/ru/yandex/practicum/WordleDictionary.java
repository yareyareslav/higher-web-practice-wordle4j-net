package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.EmptyDictionaryException;
import ru.yandex.practicum.exceptions.InvalidWordException;
import ru.yandex.practicum.exceptions.InvalidWordLengthException;
import ru.yandex.practicum.exceptions.WordNotFoundInDictionaryException;

import java.io.PrintWriter;
import java.util.*;

/**
 * Класс-словарь для игры Wordle.
 * Хранит список слов и предоставляет методы для работы с ним.
 */
public class WordleDictionary {

    public static final int WORD_LENGTH = 5;
    
    private final List<String> words;
    private final Set<String> wordSet; // Для быстрого поиска
    private final PrintWriter log;
    private final Random random;

    public WordleDictionary(List<String> words, PrintWriter log) {
        this.log = log;
        this.random = new Random();
        this.words = new ArrayList<>();
        this.wordSet = new HashSet<>();
        
        for (String word : words) {
            String normalized = normalizeWord(word);
            if (isValidWord(normalized)) {
                this.words.add(normalized);
                this.wordSet.add(normalized);
            }
        }
        
        if (this.words.isEmpty()) {
            throw new EmptyDictionaryException();
        }
        
        log.println("Словарь загружен. Количество слов: " + this.words.size());
        log.flush();
    }

    public static String normalizeWord(String word) {
        if (word == null) {
            return "";
        }
        return word.toLowerCase()
                   .replace('ё', 'е')
                   .trim();
    }

    public static boolean isValidWord(String word) {
        if (word == null || word.length() != WORD_LENGTH) {
            return false;
        }
        for (char c : word.toCharArray()) {
            if (c < 'а' || c > 'я') {
                return false;
            }
        }
        return true;
    }

    public static boolean containsOnlyRussianLetters(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        for (char c : word.toCharArray()) {
            if (c < 'а' || c > 'я') {
                return false;
            }
        }
        return true;
    }

    public void validateWord(String word) throws InvalidWordException, InvalidWordLengthException, WordNotFoundInDictionaryException {
        if (word == null || word.isEmpty()) {
            throw new InvalidWordException(word, "Введите слово");
        }
        
        String normalized = normalizeWord(word);
        
        if (!containsOnlyRussianLetters(normalized)) {
            throw new InvalidWordException(word);
        }
        
        if (normalized.length() != WORD_LENGTH) {
            throw new InvalidWordLengthException(word, WORD_LENGTH);
        }
        
        if (!contains(normalized)) {
            throw new WordNotFoundInDictionaryException(word);
        }
    }

    public boolean contains(String word) {
        return wordSet.contains(normalizeWord(word));
    }

    public String getRandomWord() {
        if (words.isEmpty()) {
            throw new EmptyDictionaryException();
        }
        return words.get(random.nextInt(words.size()));
    }

    public int size() {
        return words.size();
    }

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }

    public static String computeHint(String guess, String answer) {
        guess = normalizeWord(guess);
        answer = normalizeWord(answer);
        
        if (guess.length() != WORD_LENGTH || answer.length() != WORD_LENGTH) {
            throw new IllegalArgumentException("Оба слова должны быть длиной " + WORD_LENGTH);
        }
        
        StringBuilder hint = new StringBuilder();
        char[] answerChars = answer.toCharArray();
        char[] guessChars = guess.toCharArray();
        boolean[] usedInAnswer = new boolean[WORD_LENGTH];
        boolean[] usedInGuess = new boolean[WORD_LENGTH];

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guessChars[i] == answerChars[i]) {
                hint.append('+');
                usedInAnswer[i] = true;
                usedInGuess[i] = true;
            } else {
                hint.append(' ');
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (!usedInGuess[i]) {
                boolean found = false;
                for (int j = 0; j < WORD_LENGTH; j++) {
                    if (!usedInAnswer[j] && guessChars[i] == answerChars[j]) {
                        found = true;
                        usedInAnswer[j] = true;
                        break;
                    }
                }
                hint.setCharAt(i, found ? '^' : '-');
            }
        }
        
        return hint.toString();
    }

    public static boolean isWinningHint(String hint) {
        return hint != null && hint.equals("+++++");
    }

    public List<String> filterWords(List<Map.Entry<String, String>> attempts, Set<String> excludeWords) {
        List<String> result = new ArrayList<>();
        
        for (String word : words) {
            if (excludeWords.contains(word)) {
                continue;
            }
            
            boolean matches = true;
            for (Map.Entry<String, String> attempt : attempts) {
                String guess = attempt.getKey();
                String hint = attempt.getValue();
                
                // Проверяем, соответствует ли слово подсказке
                if (!matchesHint(word, guess, hint)) {
                    matches = false;
                    break;
                }
            }
            
            if (matches) {
                result.add(word);
            }
        }
        
        return result;
    }

    public static boolean matchesHint(String candidate, String guess, String hint) {
        String expectedHint = computeHint(guess, candidate);
        return expectedHint.equals(hint);
    }
}
