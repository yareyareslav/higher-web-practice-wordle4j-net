package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.*;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса WordleGame
 */
class WordleGameTest {

    private static PrintWriter log;
    private WordleDictionary dictionary;
    private WordleGame game;
    
    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }
    
    @BeforeEach
    void setUp() {
        List<String> words = Arrays.asList(
                "слово", "буква", "тест", "игра", "ответ",
                "карта", "мышка", "стена", "экран", "кошка",
                "книга", "ручка", "парта", "доска", "стол"
        );
        dictionary = new WordleDictionary(words, log);
        // Создаём игру с известным ответом для тестирования
        game = new WordleGame(dictionary, "слово", log);
    }
    
    @Test
    void testInitialState() {
        assertEquals(6, game.getRemainingAttempts());
        assertEquals(0, game.getUsedAttempts());
        assertFalse(game.isGameOver());
        assertFalse(game.isWon());
        assertFalse(game.isUsedHints());
        assertEquals("слово", game.getAnswer());
    }
    
    @Test
    void testMakeGuess_CorrectWord() throws WordleException {
        String hint = game.makeGuess("слово");
        
        assertEquals("+++++", hint);
        assertTrue(game.isGameOver());
        assertTrue(game.isWon());
        assertEquals(5, game.getRemainingAttempts());
        assertEquals(1, game.getUsedAttempts());
    }
    
    @Test
    void testMakeGuess_WrongWord() throws WordleException {
        String hint = game.makeGuess("буква");
        
        assertNotEquals("+++++", hint);
        assertFalse(game.isGameOver());
        assertFalse(game.isWon());
        assertEquals(5, game.getRemainingAttempts());
        assertEquals(1, game.getUsedAttempts());
    }
    
    @Test
    void testMakeGuess_SixAttempts() throws WordleException {
        game.makeGuess("буква");
        assertThrows(InvalidWordLengthException.class, () -> game.makeGuess("тест")); // 4 буквы - нужно другое слово
        game.makeGuess("карта");
        game.makeGuess("мышка");
        game.makeGuess("стена");
        game.makeGuess("экран");
        game.makeGuess("парта");
        
        assertTrue(game.isGameOver());
        assertFalse(game.isWon());
        assertEquals(0, game.getRemainingAttempts());
    }
    
    @Test
    void testMakeGuess_InvalidWord() {
        assertThrows(InvalidWordException.class, () -> game.makeGuess("word!"));
    }
    
    @Test
    void testMakeGuess_WordNotInDictionary() {
        assertThrows(WordNotFoundInDictionaryException.class, () -> game.makeGuess("нетут"));
    }
    
    @Test
    void testMakeGuess_InvalidLength() {
        assertThrows(InvalidWordLengthException.class, () -> game.makeGuess("слов"));
    }
    
    @Test
    void testMakeGuess_RepeatedWord() throws WordleException {
        game.makeGuess("буква");

        assertThrows(InvalidWordException.class, () -> game.makeGuess("буква"));
    }
    
    @Test
    void testMakeGuess_AfterGameOver() throws WordleException {
        game.makeGuess("слово");
        
        assertTrue(game.isGameOver());
        assertThrows(IllegalStateException.class, () -> game.makeGuess("буква"));
    }
    
    @Test
    void testGetHint() throws WordleException {
        String hint = game.getHint();
        
        assertNotNull(hint);
        assertEquals(5, hint.length());
        assertTrue(dictionary.contains(hint));
        assertTrue(game.isUsedHints());
    }
    
    @Test
    void testGetHint_AfterAttempt() throws WordleException {
        game.makeGuess("буква");
        
        String hint = game.getHint();
        
        assertNotNull(hint);
        assertNotEquals("буква", hint);
    }
    
    @Test
    void testGetHint_AfterGameOver() throws WordleException {
        game.makeGuess("слово");
        
        assertThrows(IllegalStateException.class, () -> game.getHint());
    }
    
    @Test
    void testGetAttempts() throws WordleException {
        game.makeGuess("буква");
        game.makeGuess("карта");
        
        List<Map.Entry<String, String>> attempts = game.getAttempts();
        
        assertEquals(2, attempts.size());
        assertEquals("буква", attempts.get(0).getKey());
        assertEquals("карта", attempts.get(1).getKey());
    }
    
    @Test
    void testHintCalculation() throws WordleException {
        String hint = game.makeGuess("кошка");

        assertEquals("-^---", hint);
    }
    
    @Test
    void testCaseInsensitive() throws WordleException {
        String hint = game.makeGuess("СЛОВО");
        assertEquals("+++++", hint);
        assertTrue(game.isWon());
    }
    
    @Test
    void testYoReplacement() throws WordleException {
        List<String> words = Arrays.asList("ёршик", "слово", "буква");
        WordleDictionary dict = new WordleDictionary(words, log);
        WordleGame g = new WordleGame(dict, "ёршик", log);
        
        // Ввод "ёлка" должен угадать "елка"
        String hint = g.makeGuess("ершик");
        assertEquals("+++++", hint);
    }
    
    @Test
    void testGameTimeTracking() throws WordleException, InterruptedException {
        Thread.sleep(100);
        game.makeGuess("слово");
        
        long gameTime = game.getGameTimeMillis();
        assertTrue(gameTime >= 100);
    }
    
    @Test
    void testRandomWordGeneration() {
        java.util.Set<String> answers = new java.util.HashSet<>();
        for (int i = 0; i < 100; i++) {
            WordleGame g = new WordleGame(dictionary, log);
            answers.add(g.getAnswer());
        }

        assertTrue(answers.size() > 1);
    }
    
    @Test
    void testHintAlgorithmFindsAnswer() throws WordleException {
        List<String> words = Arrays.asList("слово", "буква", "книга", "карта", "парта");
        WordleDictionary dict = new WordleDictionary(words, log);
        
        for (String answer : words) {
            WordleGame g = new WordleGame(dict, answer, log);

            while (!g.isGameOver()) {
                try {
                    String hint = g.getHint();
                    g.makeGuess(hint);
                } catch (NoHintsAvailableException e) {
                    fail("Подсказка должна быть доступна");
                }
            }
            
            assertTrue(g.isWon(), "Игра должна быть выиграна для ответа: " + answer);
        }
    }
}
