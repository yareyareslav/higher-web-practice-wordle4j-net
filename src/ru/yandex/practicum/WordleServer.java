package ru.yandex.practicum;

import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.handlers.LeaderboardHandler;
import ru.yandex.practicum.handlers.StatsHandler;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-сервер для сбора и отображения статистики игры Wordle.
 * Предоставляет два эндпоинта:
 * - POST /api/stats - запись результата игры
 * - GET /api/leaderboard - получение таблицы лидеров
 */
public class WordleServer {

    private static final int PORT = 8081;
    private static final String LOG_FILE = "wordle_server.log";
    
    private final HttpServer server;
    private final WordleServerStatisticLoader statsLoader;
    private final PrintWriter log;

    public WordleServer(int port, PrintWriter log) throws IOException {
        this.log = log;
        this.statsLoader = new WordleServerStatisticLoader(log);
        
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/stats", new StatsHandler(log, statsLoader));
        server.createContext("/api/leaderboard", new LeaderboardHandler(log, statsLoader));
        server.setExecutor(null);
        
        log.println("Сервер создан на порту " + port);
        log.flush();
    }

    public void start() {
        server.start();
        log.println("Сервер запущен.");
        log.flush();
        System.out.println("Wordle Server запущен на порту " + server.getAddress().getPort());
        System.out.println("Эндпоинты:");
        System.out.println("  POST /api/stats - отправка результата");
        System.out.println("  GET  /api/leaderboard - таблица лидеров");
        System.out.println("Нажмите Ctrl+C для остановки.");
    }

    public void stop() {
        server.stop(0);
        log.println("Сервер остановлен.");
        log.flush();
    }

    public static void main(String[] args) {
        PrintWriter log = null;
        
        try {
            log = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(LOG_FILE), StandardCharsets.UTF_8), true);
            
            log.println("═══════════════════════════════════════════");
            log.println("Запуск Wordle Server: " + new java.util.Date());
            log.println("═══════════════════════════════════════════");

            int port = PORT;
            if (args.length > 0) {
                try {
                    port = Integer.parseInt(args[0]);
                } catch (NumberFormatException e) {
                    log.println("Неверный формат порта, используем " + PORT);
                }
            }

            WordleServer server = new WordleServer(port, log);

            final PrintWriter finalLog = log;
            final WordleServer finalServer = server;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nОстановка сервера...");
                finalServer.stop();
                finalLog.println("Сервер завершил работу.");
                finalLog.close();
            }));
            
            server.start();

            Thread.currentThread().join();
            
        } catch (IOException e) {
            System.err.println("Ошибка запуска сервера: " + e.getMessage());
            if (log != null) {
                log.println("КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
                e.printStackTrace(log);
            }
        } catch (InterruptedException e) {
        } finally {
            if (log != null) {
                log.close();
            }
        }
    }
}
