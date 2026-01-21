package ru.yandex.practicum.exceptions;

/**
 * Исключение: словарь пуст
 */
public class EmptyDictionaryException extends RuntimeException {
    
    public EmptyDictionaryException() {
        super("Словарь пуст. Нет слов подходящей длины.");
    }
    
    public EmptyDictionaryException(String message) {
        super(message);
    }
}
