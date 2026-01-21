package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.*;

import java.io.*;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты для класса Wordle
 */
class WordleTest {

    private static PrintWriter log;
    
    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }
    
    @Test
    void testGameFlowWithCorrectGuess() throws WordleException {
        List<String> words = Arrays.asList("слово", "буква", "книга", "карта", "парта");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        WordleGame game = new WordleGame(dictionary, "слово", log);
        
        // Симулируем игру
        String input = "слово\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        
        // Прочитаем ввод и сделаем ход
        String guess = scanner.nextLine().trim();
        String hint = game.makeGuess(guess);
        
        assertEquals("+++++", hint);
        assertTrue(game.isWon());
    }
    
    @Test
    void testGameFlowWithMultipleGuesses() throws WordleException {
        List<String> words = Arrays.asList("слово", "буква", "книга", "карта", "парта");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        WordleGame game = new WordleGame(dictionary, "слово", log);
        
        // Несколько попыток
        game.makeGuess("буква");
        assertFalse(game.isGameOver());
        
        game.makeGuess("книга");
        assertFalse(game.isGameOver());
        
        game.makeGuess("слово");
        assertTrue(game.isGameOver());
        assertTrue(game.isWon());
        assertEquals(3, game.getUsedAttempts());
    }
    
    @Test
    void testFullGameWithHints() throws WordleException {
        List<String> words = Arrays.asList("слово", "буква", "книга", "карта", "парта");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        WordleGame game = new WordleGame(dictionary, "слово", log);
        
        // Играем только с подсказками
        int attempts = 0;
        while (!game.isGameOver() && attempts < 10) {
            String hint = game.getHint();
            game.makeGuess(hint);
            attempts++;
        }
        
        assertTrue(game.isWon());
        assertTrue(game.isUsedHints());
    }
    
    @Test
    void testExceptionHandling_InvalidWord() {
        List<String> words = Arrays.asList("слово", "буква", "книга");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        WordleGame game = new WordleGame(dictionary, "слово", log);
        
        // Тест различных невалидных вводов
        assertThrows(InvalidWordException.class, () -> game.makeGuess(""));
        assertThrows(InvalidWordException.class, () -> game.makeGuess("123"));
        assertThrows(InvalidWordException.class, () -> game.makeGuess("word!"));
        assertThrows(InvalidWordLengthException.class, () -> game.makeGuess("слов"));
        assertThrows(WordNotFoundInDictionaryException.class, () -> game.makeGuess("нетут"));
        
        // Игра не должна была измениться после невалидных вводов
        assertEquals(6, game.getRemainingAttempts());
        assertFalse(game.isGameOver());
    }
    
    @Test
    void testHintAlgorithmConsistency() throws WordleException {
        // Проверяем, что алгоритм подсказок работает последовательно
        List<String> words = Arrays.asList("слово", "буква", "книга", "карта", "парта");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        
        // Запускаем несколько игр и проверяем, что все выигрываются
        for (int i = 0; i < 10; i++) {
            WordleGame game = new WordleGame(dictionary, log);
            
            while (!game.isGameOver()) {
                String hint = game.getHint();
                game.makeGuess(hint);
            }
            
            assertTrue(game.isWon(), "Игра должна быть выиграна");
        }
    }
    
    @Test
    void testGameStatistics() throws WordleException {
        List<String> words = Arrays.asList("слово", "буква", "книга");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        WordleGame game = new WordleGame(dictionary, "слово", log);
        
        game.makeGuess("буква");
        game.makeGuess("книга");
        game.makeGuess("слово");
        
        assertEquals(3, game.getUsedAttempts());
        assertEquals(3, game.getRemainingAttempts());
        assertTrue(game.isWon());
        assertFalse(game.isUsedHints());
        assertTrue(game.getGameTimeMillis() >= 0);
    }
    
    @Test
    void testDictionaryNormalization() {
        // Проверяем, что словарь корректно нормализует слова
        List<String> words = Arrays.asList("СЛОВО", "Буква", "кнИГа", "тёрка");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        
        assertTrue(dictionary.contains("слово"));
        assertTrue(dictionary.contains("СЛОВО"));
        assertTrue(dictionary.contains("буква"));
        assertTrue(dictionary.contains("книга"));
        assertTrue(dictionary.contains("терка")); // ё -> е
    }
    
    @Test
    void testHintComputation() {
        // Тестируем различные сценарии вычисления подсказок
        
        // Все буквы правильные
        assertEquals("+++++", WordleDictionary.computeHint("слово", "слово"));
        
        // Все буквы неправильные
        assertEquals("-----", WordleDictionary.computeHint("абвгд", "ежзик"));
        
        // Смешанный случай
        String hint = WordleDictionary.computeHint("буква", "кубок");
        assertNotNull(hint);
        assertEquals(5, hint.length());
        
        // Повторяющиеся буквы
        hint = WordleDictionary.computeHint("аааба", "бабаа");
        assertNotNull(hint);
        assertEquals(5, hint.length());
    }
    
    @Test
    void testGameLoss() throws WordleException {
        List<String> words = Arrays.asList("слово", "буква", "книга", "карта", "парта", "ручка", "доска");
        WordleDictionary dictionary = new WordleDictionary(words, log);
        WordleGame game = new WordleGame(dictionary, "слово", log);
        
        // Делаем 6 неправильных попыток
        game.makeGuess("буква");
        game.makeGuess("книга");
        game.makeGuess("карта");
        game.makeGuess("парта");
        game.makeGuess("ручка");
        game.makeGuess("доска");
        
        assertTrue(game.isGameOver());
        assertFalse(game.isWon());
        assertEquals(0, game.getRemainingAttempts());
        assertEquals("слово", game.getAnswer());
    }
}
