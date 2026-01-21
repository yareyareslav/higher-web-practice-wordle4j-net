package ru.yandex.practicum.exceptions;

/**
 * Базовое исключение для игровых ситуаций Wordle
 */
public class WordleException extends Exception {
    
    public WordleException(String message) {
        super(message);
    }
    
    public WordleException(String message, Throwable cause) {
        super(message, cause);
    }
}
