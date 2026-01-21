package ru.yandex.practicum.handlers;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.WordleServerStatisticLoader;
import ru.yandex.practicum.model.LeaderboardResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

public class LeaderboardHandler extends BaseHttpHandler {
    private final PrintWriter log;
    private final WordleServerStatisticLoader statsLoader;

    public LeaderboardHandler(PrintWriter log, WordleServerStatisticLoader statsLoader) {
        this.log = log;
        this.statsLoader = statsLoader;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        log.println("Запрос: " + exchange.getRequestMethod() + " " + exchange.getRequestURI());
        log.flush();

        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
            String nickname = params.get("nickname");

            LeaderboardResponse leaderboard = statsLoader.getLeaderboard(nickname);

            String response = gson.toJson(leaderboard);
            sendResponse(exchange, 200, response);

        } catch (Exception e) {
            log.println("Ошибка обработки запроса: " + e.getMessage());
            e.printStackTrace(log);
            log.flush();
            sendError(exchange, 500, "Internal Server Error: " + e.getMessage());
        }
    }
}
