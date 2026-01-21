package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.DictionaryLoadException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс-загрузчик словарей из файлов.
 * Отвечает за чтение файлов в правильной кодировке.
 */
public class WordleDictionaryLoader {

    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary loadFromFile(String filename) throws DictionaryLoadException {
        log.println("Загрузка словаря из файла: " + filename);
        log.flush();
        
        File file = new File(filename);
        if (!file.exists()) {
            throw new DictionaryLoadException("Файл словаря не найден: " + filename);
        }
        
        if (!file.canRead()) {
            throw new DictionaryLoadException("Невозможно прочитать файл словаря: " + filename);
        }
        
        List<String> words = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            
            String line;
            int totalLines = 0;
            
            while ((line = reader.readLine()) != null) {
                totalLines++;
                String trimmed = line.trim();

                if (!trimmed.isEmpty() && !trimmed.contains(" ") && !trimmed.contains("-")) {
                    words.add(trimmed);
                }
            }
            
            log.println("Прочитано строк: " + totalLines);
            log.println("Валидных слов для обработки: " + words.size());
            log.flush();
            
        } catch (IOException e) {
            throw new DictionaryLoadException("Ошибка чтения файла словаря: " + e.getMessage(), e);
        }
        
        if (words.isEmpty()) {
            throw new DictionaryLoadException("Файл словаря пуст или не содержит подходящих слов");
        }
        
        return new WordleDictionary(words, log);
    }
}
