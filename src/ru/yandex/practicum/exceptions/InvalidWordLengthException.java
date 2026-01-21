package ru.yandex.practicum.exceptions;

/**
 * Исключение: неверная длина слова
 */
public class InvalidWordLengthException extends WordleException {
    
    private final String word;
    private final int expectedLength;
    
    public InvalidWordLengthException(String word, int expectedLength) {
        super("Слово '" + word + "' должно содержать " + expectedLength + " букв, а содержит " + word.length());
        this.word = word;
        this.expectedLength = expectedLength;
    }
    
    public String getWord() {
        return word;
    }
    
    public int getExpectedLength() {
        return expectedLength;
    }
}
