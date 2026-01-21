package ru.yandex.practicum.exceptions;

/**
 * Исключение при загрузке словаря (системное исключение)
 */
public class DictionaryLoadException extends RuntimeException {
    
    public DictionaryLoadException(String message) {
        super(message);
    }
    
    public DictionaryLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
