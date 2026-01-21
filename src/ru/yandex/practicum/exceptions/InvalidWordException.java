package ru.yandex.practicum.exceptions;

/**
 * Исключение: некорректное слово (содержит недопустимые символы)
 */
public class InvalidWordException extends WordleException {
    
    private final String word;
    
    public InvalidWordException(String word) {
        super("Слово '" + word + "' содержит недопустимые символы. Допускаются только русские буквы.");
        this.word = word;
    }
    
    public InvalidWordException(String word, String message) {
        super(message);
        this.word = word;
    }
    
    public String getWord() {
        return word;
    }
}
