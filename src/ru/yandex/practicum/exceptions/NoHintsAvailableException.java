package ru.yandex.practicum.exceptions;

/**
 * Исключение: нет доступных подсказок
 */
public class NoHintsAvailableException extends WordleException {
    
    public NoHintsAvailableException() {
        super("Нет подходящих слов для подсказки");
    }
}
