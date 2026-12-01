package com.potionrush.backend;

import com.potionrush.backend.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApiEndpointTests {

    @LocalServerPort
    private int port;

    @Autowired
    private PlayerRepository playerRepository;

    private final HttpClient http = HttpClient.newHttpClient();

    @BeforeEach
    void resetDb() {
        playerRepository.deleteAll();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(url(path)))
            .header("Content-Type", "application/json")
            .header("Origin", "http://localhost:8080")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(url(path)))
            .header("Origin", "http://localhost:8080")
            .GET()
            .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void endToEndHttpAuthProgressAndLeaderboardFlow() throws Exception {
        // 1. Health check
        HttpResponse<String> health = get("/api/health");
        assertEquals(200, health.statusCode());
        assertTrue(health.body().contains("\"status\":\"UP\""));

        // 2. Register with symbols & valid credentials -> 201 Created
        HttpResponse<String> reg1 = post(
            "/api/auth/register",
            "{\"username\":\"gaby!1\",\"password\":\"p@ss#1\"}"
        );
        assertEquals(201, reg1.statusCode());
        assertTrue(reg1.body().contains("\"username\":\"gaby!1\""));
        assertFalse(reg1.body().contains("passwordHash"));

        // 3. Duplicate username -> 409 Conflict
        HttpResponse<String> dup = post(
            "/api/auth/register",
            "{\"username\":\"GABY!1\",\"password\":\"9999\"}"
        );
        assertEquals(409, dup.statusCode());

        // 4. Space in password -> 400 Bad Request
        HttpResponse<String> badSpace = post(
            "/api/auth/register",
            "{\"username\":\"player2\",\"password\":\"pa ss\"}"
        );
        assertEquals(400, badSpace.statusCode());

        // 5. Register second player & login
        HttpResponse<String> reg2 = post(
            "/api/auth/register",
            "{\"username\":\"alicia\",\"password\":\"1234\"}"
        );
        assertEquals(201, reg2.statusCode());

        HttpResponse<String> badLogin = post(
            "/api/auth/login",
            "{\"username\":\"alicia\",\"password\":\"wrong\"}"
        );
        assertEquals(401, badLogin.statusCode());

        // 6. Save completed days
        HttpResponse<String> save1 = post(
            "/api/progress/save",
            "{\"username\":\"gaby!1\",\"completedDay\":2,\"dayCoins\":130,\"totalCoins\":230,\"reputation\":4}"
        );
        assertEquals(200, save1.statusCode());
        assertTrue(save1.body().contains("\"savedDay\":3"));
        assertTrue(save1.body().contains("\"hasSavedGame\":true"));

        HttpResponse<String> save2 = post(
            "/api/progress/save",
            "{\"username\":\"alicia\",\"completedDay\":2,\"dayCoins\":175,\"totalCoins\":275,\"reputation\":5}"
        );
        assertEquals(200, save2.statusCode());

        // 7. Login returns saved progress
        HttpResponse<String> login = post(
            "/api/auth/login",
            "{\"username\":\"gaby!1\",\"password\":\"p@ss#1\"}"
        );
        assertEquals(200, login.statusCode());
        assertTrue(login.body().contains("\"savedDay\":3"));
        assertTrue(login.body().contains("\"highestDay\":2"));
        assertTrue(login.body().contains("\"highestDayCoins\":130"));

        // 8. Leaderboard ranks alicia #1 (Day 2, 175) before gaby!1 #2 (Day 2, 130)
        HttpResponse<String> board = get("/api/leaderboard?limit=10");
        assertEquals(200, board.statusCode());
        int aliciaIndex = board.body().indexOf("\"alicia\"");
        int gabyIndex = board.body().indexOf("\"gaby!1\"");
        assertTrue(aliciaIndex > 0 && gabyIndex > aliciaIndex);
        assertEquals("*", board.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
    }
}
