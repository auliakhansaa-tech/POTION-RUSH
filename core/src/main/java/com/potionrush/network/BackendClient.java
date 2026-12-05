package com.potionrush.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.List;

public class BackendClient {

    // Ganti URL ini ke URL server online (misal Render/Railway) setelah backend di-deploy.
    public static final String DEFAULT_BASE_URL = "http://localhost:8081";
    private static final int TIMEOUT_MS = 60000;

    private final String baseUrl;
    private final JsonReader jsonReader = new JsonReader();

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    public BackendClient() {
        this(resolveBaseUrl());
    }

    public BackendClient(String baseUrl) {
        this.baseUrl = trimTrailingSlash(baseUrl);
    }

    private static String resolveBaseUrl() {
        try {
            String override = System.getProperty("potionrush.api.url");
            if (override != null && !override.trim().isEmpty()) {
                return override.trim();
            }
        } catch (Throwable ignored) {
            // TeaVM/browser environment may not expose system properties.
        }
        return DEFAULT_BASE_URL;
    }

    private static String trimTrailingSlash(String url) {
        if (url == null || url.isEmpty()) {
            return DEFAULT_BASE_URL;
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void register(String username, String password, ApiCallback<PlayerData> callback) {
        String body = "{\"username\":\"" + escapeJson(username)
            + "\",\"password\":\"" + escapeJson(password) + "\"}";
        sendPost("/api/auth/register", body, callback, this::parsePlayerData);
    }

    public void login(String username, String password, ApiCallback<PlayerData> callback) {
        String body = "{\"username\":\"" + escapeJson(username)
            + "\",\"password\":\"" + escapeJson(password) + "\"}";
        sendPost("/api/auth/login", body, callback, this::parsePlayerData);
    }

    public void saveProgress(
        String username,
        int completedDay,
        int dayCoins,
        int totalCoins,
        int reputation,
        ApiCallback<PlayerData> callback
    ) {
        String body = "{\"username\":\"" + escapeJson(username)
            + "\",\"completedDay\":" + completedDay
            + ",\"dayCoins\":" + dayCoins
            + ",\"totalCoins\":" + totalCoins
            + ",\"reputation\":" + reputation + "}";
        sendPost("/api/progress/save", body, callback, this::parsePlayerData);
    }

    public void clearProgress(String username, ApiCallback<PlayerData> callback) {
        String body = "{\"username\":\"" + escapeJson(username) + "\"}";
        sendPost("/api/progress/clear", body, callback, this::parsePlayerData);
    }

    public void fetchLeaderboard(int limit, ApiCallback<List<LeaderboardEntry>> callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(baseUrl + "/api/leaderboard?limit=" + limit);
        request.setTimeOut(TIMEOUT_MS);
        request.setHeader("Accept", "application/json");
        executeRequest(request, callback, this::parseLeaderboard);
    }

    private interface ResponseParser<T> {
        T parse(String responseBody);
    }

    private <T> void sendPost(
        String path,
        String jsonBody,
        ApiCallback<T> callback,
        ResponseParser<T> parser
    ) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(baseUrl + path);
        request.setTimeOut(TIMEOUT_MS);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");
        request.setContent(jsonBody);
        executeRequest(request, callback, parser);
    }

    private <T> void executeRequest(
        Net.HttpRequest request,
        ApiCallback<T> callback,
        ResponseParser<T> parser
    ) {
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                String body = httpResponse.getResultAsString();

                if (status >= 200 && status < 300) {
                    try {
                        T parsed = parser.parse(body);
                        postSuccess(callback, parsed);
                    } catch (Exception e) {
                        postError(callback, "Invalid response from server.");
                    }
                } else {
                    postError(callback, extractErrorMessage(body, status));
                }
            }

            @Override
            public void failed(Throwable t) {
                postError(callback, "Cannot reach the server. Please try again in a moment.");
            }

            @Override
            public void cancelled() {
                postError(callback, "Request cancelled.");
            }
        });
    }

    private <T> void postSuccess(ApiCallback<T> callback, T value) {
        if (callback == null) {
            return;
        }
        Gdx.app.postRunnable(() -> callback.onSuccess(value));
    }

    private <T> void postError(ApiCallback<T> callback, String error) {
        if (callback == null) {
            return;
        }
        Gdx.app.postRunnable(() -> callback.onError(error));
    }

    PlayerData parsePlayerData(String body) {
        JsonValue root = jsonReader.parse(body);
        return new PlayerData(
            root.getString("username", ""),
            root.getInt("savedDay", 1),
            root.getInt("savedTotalCoins", 0),
            root.getInt("savedReputation", 5),
            root.getBoolean("hasSavedGame", false),
            root.getInt("highestDay", 0),
            root.getInt("highestDayCoins", 0)
        );
    }

    List<LeaderboardEntry> parseLeaderboard(String body) {
        JsonValue root = jsonReader.parse(body);
        List<LeaderboardEntry> entries = new ArrayList<>();

        if (root != null && root.isArray()) {
            for (JsonValue item : root) {
                entries.add(new LeaderboardEntry(
                    item.getInt("rank", entries.size() + 1),
                    item.getString("username", ""),
                    item.getInt("highestDay", 0),
                    item.getInt("highestDayCoins", 0)
                ));
            }
        }
        return entries;
    }

    String extractErrorMessage(String body, int status) {
        if (body != null && !body.trim().isEmpty()) {
            try {
                JsonValue root = jsonReader.parse(body);
                if (root != null && root.has("message")) {
                    return root.getString("message");
                }
                if (root != null && root.has("error")) {
                    return root.getString("error");
                }
            } catch (Exception ignored) {
                return body.trim();
            }
        }
        return "Server error (HTTP " + status + ").";
    }

    public static String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length() + 8);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        String hex = Integer.toHexString(c);
                        sb.append("\\u");
                        for (int p = hex.length(); p < 4; p++) {
                            sb.append('0');
                        }
                        sb.append(hex);
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }
}
