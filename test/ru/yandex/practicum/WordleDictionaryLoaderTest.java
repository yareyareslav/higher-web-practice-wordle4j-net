package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.exceptions.DictionaryLoadException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса WordleDictionaryLoader
 */
class WordleDictionaryLoaderTest {

    private PrintWriter log;

    private File file;
    
    @BeforeEach
    public void setUpLog() throws IOException {
        log = new PrintWriter(System.out, true);
        file = File.createTempFile("dict", ".txt");
        file.deleteOnExit();
    }
    
    @Test
    void testLoadFromStream() throws IOException {;
        file.deleteOnExit();
        String fileContent = String.join("\r\n",
                "проба", "слово", "буква", "челка", "бренд"
        );
        Files.writeString(file.toPath(), fileContent);
        
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.loadFromFile(file.getAbsolutePath());
        
        assertEquals(5, dictionary.size());
        assertTrue(dictionary.contains("слово"));
        assertTrue(dictionary.contains("буква"));
    }
    
    @Test
    void testLoadFromStream_WithInvalidWords() throws IOException {
        String fileContent = String.join("\r\n",
                "word", "слово", "слов", "челка", "бренд"
        );
        Files.writeString(file.toPath(), fileContent);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.loadFromFile(file.getAbsolutePath());
        
        // "word" (английское) и "слов" (4 буквы) должны быть отфильтрованы
        assertEquals(3, dictionary.size());
        assertTrue(dictionary.contains("слово"));
        assertFalse(dictionary.contains("word"));
        assertFalse(dictionary.contains("слов"));
    }
    
    @Test
    void testLoadFromStream_WithCompoundWords() throws IOException {
        String fileContent = String.join("\r\n",
                "слово", "а-ля", "два слова", "буква"
        );
        Files.writeString(file.toPath(), fileContent);
        
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.loadFromFile(file.getAbsolutePath());
        
        // Составные слова с дефисом и пробелом должны быть отфильтрованы
        assertEquals(2, dictionary.size());
    }
    
    @Test
    void testLoadFromStream_EmptyStream() throws IOException {
        String fileContent = "";
        Files.writeString(file.toPath(), fileContent);
        
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        
        assertThrows(DictionaryLoadException.class, () -> loader.loadFromFile(file.getAbsolutePath()));
    }
    
    @Test
    void testLoadFromStream_OnlyInvalidWords() throws IOException {
        String fileContent = String.join("\r\n",
                "word", "test", "слов", "слововввв"
        );
        Files.writeString(file.toPath(), fileContent);
        
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        
        // Все слова невалидны, словарь будет пуст
        assertThrows(Exception.class, () -> loader.loadFromFile(file.getAbsolutePath()));
    }
    
    @Test
    void testLoadFromFile_NotFound() {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        
        assertThrows(DictionaryLoadException.class, 
                () -> loader.loadFromFile("nonexistent_file.txt"));
    }
    
    @Test
    void testLoadFromStream_WithYoLetter() throws IOException {
        String fileContent = String.join("\r\n",
                "ёлка", "ёршик", "всего"
        );
        Files.writeString(file.toPath(), fileContent);
        
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.loadFromFile(file.getAbsolutePath());
        
        // ё заменяется на е, слова нормализуются
        assertFalse(dictionary.contains("елка"));
        assertTrue(dictionary.contains("ершик"));
        assertTrue(dictionary.contains("всего"));
    }
}
