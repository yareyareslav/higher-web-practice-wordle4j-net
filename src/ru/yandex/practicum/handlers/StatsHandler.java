package ru.yandex.practicum.handlers;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.WordleServerStatisticLoader;
import ru.yandex.practicum.model.PlayerStats;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class StatsHandler extends BaseHttpHandler {

    private final PrintWriter log;
    private final WordleServerStatisticLoader statsLoader;

    public StatsHandler(PrintWriter log, WordleServerStatisticLoader statsLoader) {
        this.log = log;
        this.statsLoader = statsLoader;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        log.println("Запрос: " + exchange.getRequestMethod() + " " + exchange.getRequestURI());
        log.flush();

        // Добавляем CORS заголовки
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            String body;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                body = sb.toString();
            }

            log.println("Тело запроса: " + body);
            log.flush();

            PlayerStats stats = gson.fromJson(body, PlayerStats.class);

            if (stats == null || stats.getNickname() == null || stats.getNickname().isEmpty()) {
                sendError(exchange, 400, "Invalid request: nickname is required");
                return;
            }

            statsLoader.addGameResult(stats);

            String response = "{\"status\": \"success\", \"message\": \"Stats recorded\"}";
            sendResponse(exchange, 200, response);

        } catch (Exception e) {
            log.println("Ошибка обработки запроса: " + e.getMessage());
            e.printStackTrace(log);
            log.flush();
            sendError(exchange, 500, "Internal Server Error: " + e.getMessage());
        }
    }
}