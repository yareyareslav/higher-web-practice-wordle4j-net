package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для классов исключений
 */
class ExceptionsTest {

    @Test
    void testWordleException() {
        WordleException ex = new WordleException("Test message");
        assertEquals("Test message", ex.getMessage());
        
        Throwable cause = new RuntimeException("Cause");
        WordleException exWithCause = new WordleException("Test", cause);
        assertEquals(cause, exWithCause.getCause());
    }
    
    @Test
    void testWordNotFoundInDictionaryException() {
        WordNotFoundInDictionaryException ex = new WordNotFoundInDictionaryException("тест");
        
        assertEquals("тест", ex.getWord());
        assertTrue(ex.getMessage().contains("тест"));
        assertTrue(ex.getMessage().contains("не найдено"));
    }
    
    @Test
    void testInvalidWordLengthException() {
        InvalidWordLengthException ex = new InvalidWordLengthException("слов", 5);
        
        assertEquals("слов", ex.getWord());
        assertEquals(5, ex.getExpectedLength());
        assertTrue(ex.getMessage().contains("слов"));
        assertTrue(ex.getMessage().contains("5"));
    }
    
    @Test
    void testInvalidWordException() {
        InvalidWordException ex = new InvalidWordException("word123");
        
        assertEquals("word123", ex.getWord());
        assertTrue(ex.getMessage().contains("word123"));
        assertTrue(ex.getMessage().contains("недопустимые символы"));
        
        // Тест с кастомным сообщением
        InvalidWordException exCustom = new InvalidWordException("test", "Custom message");
        assertEquals("Custom message", exCustom.getMessage());
        assertEquals("test", exCustom.getWord());
    }
    
    @Test
    void testDictionaryLoadException() {
        DictionaryLoadException ex = new DictionaryLoadException("File not found");
        assertEquals("File not found", ex.getMessage());
        assertTrue(ex instanceof RuntimeException);
        
        Throwable cause = new java.io.FileNotFoundException("test.txt");
        DictionaryLoadException exWithCause = new DictionaryLoadException("Error", cause);
        assertEquals(cause, exWithCause.getCause());
    }
    
    @Test
    void testEmptyDictionaryException() {
        EmptyDictionaryException ex = new EmptyDictionaryException();
        assertTrue(ex.getMessage().contains("пуст"));
        
        EmptyDictionaryException exCustom = new EmptyDictionaryException("Custom message");
        assertEquals("Custom message", exCustom.getMessage());
    }
    
    @Test
    void testNoHintsAvailableException() {
        NoHintsAvailableException ex = new NoHintsAvailableException();
        assertTrue(ex.getMessage().contains("подсказ"));
    }
}
