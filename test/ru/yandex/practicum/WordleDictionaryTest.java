package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.*;

import java.io.PrintWriter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса WordleDictionary
 */
class WordleDictionaryTest {

    private static PrintWriter log;
    private WordleDictionary dictionary;
    
    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }
    
    @BeforeEach
    void setUp() {
        List<String> words = Arrays.asList(
                "слово", "буква", "тест", "игра", "ответ",
                "карта", "мышка", "стена", "экран", "кошка"
        );
        dictionary = new WordleDictionary(words, log);
    }
    
    @Test
    void testNormalizeWord() {
        assertEquals("слово", WordleDictionary.normalizeWord("СЛОВО"));
        assertEquals("слово", WordleDictionary.normalizeWord("СлОвО"));
        assertEquals("елка", WordleDictionary.normalizeWord("Ёлка"));
        assertEquals("елка", WordleDictionary.normalizeWord("ёлка"));
        assertEquals("", WordleDictionary.normalizeWord(null));
        assertEquals("слово", WordleDictionary.normalizeWord("  слово  "));
    }
    
    @Test
    void testIsValidWord() {
        assertTrue(WordleDictionary.isValidWord("слово"));
        assertTrue(WordleDictionary.isValidWord("буква"));
        assertFalse(WordleDictionary.isValidWord("word"));  // английские буквы
        assertFalse(WordleDictionary.isValidWord("слов"));  // 4 буквы
        assertFalse(WordleDictionary.isValidWord("словоо")); // 6 букв
        assertFalse(WordleDictionary.isValidWord(null));
        assertFalse(WordleDictionary.isValidWord(""));
        assertFalse(WordleDictionary.isValidWord("сло во")); // с пробелом
    }
    
    @Test
    void testContainsOnlyRussianLetters() {
        assertTrue(WordleDictionary.containsOnlyRussianLetters("слово"));
        assertTrue(WordleDictionary.containsOnlyRussianLetters("абвгд"));
        assertFalse(WordleDictionary.containsOnlyRussianLetters("word"));
        assertFalse(WordleDictionary.containsOnlyRussianLetters("слов1"));
        assertFalse(WordleDictionary.containsOnlyRussianLetters(""));
        assertFalse(WordleDictionary.containsOnlyRussianLetters(null));
    }
    
    @Test
    void testContains() {
        assertTrue(dictionary.contains("слово"));
        assertTrue(dictionary.contains("СЛОВО"));
        assertTrue(dictionary.contains("СлОвО"));
        assertFalse(dictionary.contains("нетут"));
    }
    
    @Test
    void testGetRandomWord() {
        String word = dictionary.getRandomWord();
        assertNotNull(word);
        assertEquals(5, word.length());
        assertTrue(dictionary.contains(word));
    }
    
    @Test
    void testSize() {
        assertEquals(8, dictionary.size());
    }
    
    @Test
    void testValidateWord_Valid() throws WordleException {
        assertDoesNotThrow(() -> dictionary.validateWord("слово"));
        assertDoesNotThrow(() -> dictionary.validateWord("СЛОВО"));
    }
    
    @Test
    void testValidateWord_InvalidCharacters() {
        assertThrows(InvalidWordException.class, () -> dictionary.validateWord("word!"));
        assertThrows(InvalidWordException.class, () -> dictionary.validateWord("слов1"));
    }
    
    @Test
    void testValidateWord_InvalidLength() {
        assertThrows(InvalidWordLengthException.class, () -> dictionary.validateWord("слов"));
        assertThrows(InvalidWordLengthException.class, () -> dictionary.validateWord("словоо"));
    }
    
    @Test
    void testValidateWord_NotInDictionary() {
        assertThrows(WordNotFoundInDictionaryException.class, () -> dictionary.validateWord("нетут"));
    }
    
    @Test
    void testValidateWord_EmptyOrNull() {
        assertThrows(InvalidWordException.class, () -> dictionary.validateWord(""));
        assertThrows(InvalidWordException.class, () -> dictionary.validateWord(null));
    }
    
    @Test
    void testComputeHint_AllCorrect() {
        String hint = WordleDictionary.computeHint("слово", "слово");
        assertEquals("+++++", hint);
    }
    
    @Test
    void testComputeHint_AllWrong() {
        String hint = WordleDictionary.computeHint("мышка", "буква");
        // м - нет, ы - нет, ш - нет, к - есть но не на месте, а - на месте
        assertEquals("---^+", hint);
    }
    
    @Test
    void testComputeHint_Mixed() {
        String hint = WordleDictionary.computeHint("буква", "кубок");
        // б - есть не на месте, у - на месте, к - есть не на месте, в - нет, а - нет
        assertEquals("^+^--", hint);
    }
    
    @Test
    void testComputeHint_RepeatingLetters() {
        // Тестируем повторяющиеся буквы
        String hint = WordleDictionary.computeHint("аааба", "бабаа");
        // Должен корректно обрабатывать повторы
        assertNotNull(hint);
        assertEquals(5, hint.length());
    }
    
    @Test
    void testIsWinningHint() {
        assertTrue(WordleDictionary.isWinningHint("+++++"));
        assertFalse(WordleDictionary.isWinningHint("++++^"));
        assertFalse(WordleDictionary.isWinningHint("-----"));
        assertFalse(WordleDictionary.isWinningHint(null));
    }
    
    @Test
    void testMatchesHint() {
        assertTrue(WordleDictionary.matchesHint("слово", "слово", "+++++"));

        String expectedHint = WordleDictionary.computeHint("слово", "буква");
        assertTrue(WordleDictionary.matchesHint("буква", "слово", expectedHint));
    }
    
    @Test
    void testFilterWords() {
        List<Map.Entry<String, String>> attempts = new ArrayList<>();

        String hint = WordleDictionary.computeHint("кошка", "мышка");
        attempts.add(new AbstractMap.SimpleEntry<>("кошка", hint));
        
        List<String> filtered = dictionary.filterWords(attempts, new HashSet<>(Collections.singletonList("кошка")));

        assertTrue(filtered.contains("мышка"));
        assertFalse(filtered.contains("кошка"));
    }
    
    @Test
    void testEmptyDictionaryThrowsException() {
        assertThrows(EmptyDictionaryException.class, () -> {
            new WordleDictionary(Collections.emptyList(), log);
        });
    }
    
    @Test
    void testDictionaryFiltersInvalidWords() {
        List<String> words = Arrays.asList(
                "слово",    // валидно
                "word",     // английское
                "слов",     // 4 буквы
                "буква",    // валидно
                "словоо",   // 6 букв
                "игра!"     // спецсимвол
        );
        WordleDictionary dict = new WordleDictionary(words, log);
        assertEquals(2, dict.size()); // только "слово" и "буква"
    }
}
