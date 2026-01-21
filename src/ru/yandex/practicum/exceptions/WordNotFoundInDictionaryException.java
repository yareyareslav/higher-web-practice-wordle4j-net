package ru.yandex.practicum.exceptions;

/**
 * Исключение: слово не найдено в словаре
 */
public class WordNotFoundInDictionaryException extends WordleException {
    
    private final String word;
    
    public WordNotFoundInDictionaryException(String word) {
        super("Слово '" + word + "' не найдено в словаре");
        this.word = word;
    }
    
    public String getWord() {
        return word;
    }
}
