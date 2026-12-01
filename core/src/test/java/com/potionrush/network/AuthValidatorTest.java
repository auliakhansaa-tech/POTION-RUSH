package com.potionrush.network;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AuthValidatorTest {

    @Test
    void menerimaHurufAngkaKombinasiDanSimbolMinimalEmpatKarakter() {
        assertNull(AuthValidator.validateCredentials("abcd", "efgh"));
        assertNull(AuthValidator.validateCredentials("1234", "5678"));
        assertNull(AuthValidator.validateCredentials("ab12", "xy90"));
        assertNull(AuthValidator.validateCredentials("!@#$", "p@ss!1"));
        assertNull(AuthValidator.validateCredentials("gaby_2026!", "k0de#kuat"));
    }

    @Test
    void menolakKurangDariEmpatKarakterAtauNull() {
        assertNotNull(AuthValidator.validateUsername(null));
        assertNotNull(AuthValidator.validateUsername(""));
        assertNotNull(AuthValidator.validateUsername("abc"));
        assertNotNull(AuthValidator.validatePassword("123"));
        assertNotNull(AuthValidator.validateCredentials("abcd", "12!"));
    }

    @Test
    void menolakSpasiDanWhitespace() {
        assertNotNull(AuthValidator.validateUsername("ab cd"));
        assertNotNull(AuthValidator.validateUsername(" abcd"));
        assertNotNull(AuthValidator.validateUsername("abcd "));
        assertNotNull(AuthValidator.validatePassword("pass\tword"));
        assertNotNull(AuthValidator.validatePassword("pass\nword"));
    }

    @Test
    void escapeJsonMenanganiSimbolKhusus() {
        String escaped = BackendClient.escapeJson("p@ss\"\\word!");
        assertEquals("p@ss\\\"\\\\word!", escaped);
    }

    @Test
    void parsePlayerDataDanLeaderboardDariJson() {
        BackendClient client = new BackendClient("http://localhost:8080");

        PlayerData player = client.parsePlayerData(
            "{\"username\":\"gaby!1\",\"savedDay\":3,\"savedTotalCoins\":260,"
                + "\"savedReputation\":4,\"hasSavedGame\":true,"
                + "\"highestDay\":2,\"highestDayCoins\":150}"
        );
        assertEquals("gaby!1", player.getUsername());
        assertEquals(3, player.getSavedDay());
        assertEquals(260, player.getSavedTotalCoins());
        assertEquals(4, player.getSavedReputation());
        assertTrue(player.hasSavedGame());
        assertEquals(2, player.getHighestDay());
        assertEquals(150, player.getHighestDayCoins());

        List<LeaderboardEntry> board = client.parseLeaderboard(
            "[{\"rank\":1,\"username\":\"alicia\",\"highestDay\":2,\"highestDayCoins\":180},"
                + "{\"rank\":2,\"username\":\"gaby!1\",\"highestDay\":2,\"highestDayCoins\":150}]"
        );
        assertEquals(2, board.size());
        assertEquals(1, board.get(0).getRank());
        assertEquals("alicia", board.get(0).getUsername());
        assertEquals(2, board.get(0).getHighestDay());
        assertEquals(180, board.get(0).getHighestDayCoins());
    }
}
