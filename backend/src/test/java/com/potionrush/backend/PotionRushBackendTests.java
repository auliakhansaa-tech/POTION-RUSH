package com.potionrush.backend;

import com.potionrush.backend.dto.AuthRequest;
import com.potionrush.backend.dto.LeaderboardEntryResponse;
import com.potionrush.backend.dto.PlayerResponse;
import com.potionrush.backend.dto.SaveProgressRequest;
import com.potionrush.backend.exception.ApiException;
import com.potionrush.backend.repository.PlayerRepository;
import com.potionrush.backend.service.PlayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PotionRushBackendTests {

    @Autowired
    private PlayerService playerService;

    @Autowired
    private PlayerRepository playerRepository;

    @BeforeEach
    void cleanDatabase() {
        playerRepository.deleteAll();
    }

    @Test
    void registerBerhasilDenganHurufAngkaKombinasiDanSimbol() {
        PlayerResponse p1 = playerService.register(new AuthRequest("abcd", "efgh"));
        PlayerResponse p2 = playerService.register(new AuthRequest("1234", "5678"));
        PlayerResponse p3 = playerService.register(new AuthRequest("gaby_1!", "p@ss#99"));

        assertEquals("abcd", p1.getUsername());
        assertEquals("1234", p2.getUsername());
        assertEquals("gaby_1!", p3.getUsername());
        assertFalse(p1.isHasSavedGame());
        assertEquals(0, p1.getHighestDay());
    }

    @Test
    void registerMenolakUsernameDuplikatTermasukBedaHurufBesarKecil() {
        playerService.register(new AuthRequest("Gabriella", "pass1234"));

        ApiException ex = assertThrows(
            ApiException.class,
            () -> playerService.register(new AuthRequest("gabriella", "other999"))
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void registerMenolakKurangDariEmpatKarakterAtauAdaSpasi() {
        ApiException shortUser = assertThrows(
            ApiException.class,
            () -> playerService.register(new AuthRequest("abc", "1234"))
        );
        assertEquals(HttpStatus.BAD_REQUEST, shortUser.getStatus());

        ApiException shortPass = assertThrows(
            ApiException.class,
            () -> playerService.register(new AuthRequest("abcd", "12!"))
        );
        assertEquals(HttpStatus.BAD_REQUEST, shortPass.getStatus());

        ApiException spaceUser = assertThrows(
            ApiException.class,
            () -> playerService.register(new AuthRequest("ga by", "1234"))
        );
        assertEquals(HttpStatus.BAD_REQUEST, spaceUser.getStatus());

        ApiException spacePass = assertThrows(
            ApiException.class,
            () -> playerService.register(new AuthRequest("gaby", "pa ss"))
        );
        assertEquals(HttpStatus.BAD_REQUEST, spacePass.getStatus());
    }

    @Test
    void loginBerhasilDanMenolakPasswordSalah() {
        playerService.register(new AuthRequest("alicia!1", "rahasia#1"));

        PlayerResponse loggedIn = playerService.login(new AuthRequest("alicia!1", "rahasia#1"));
        assertEquals("alicia!1", loggedIn.getUsername());

        ApiException wrongPass = assertThrows(
            ApiException.class,
            () -> playerService.login(new AuthRequest("alicia!1", "salah123"))
        );
        assertEquals(HttpStatus.UNAUTHORIZED, wrongPass.getStatus());
    }

    @Test
    void autoSaveProgressDanUrutanLeaderboardBerdasarkanDayTertinggiLaluKoinHariItu() {
        playerService.register(new AuthRequest("alicia", "pass1111"));
        playerService.register(new AuthRequest("gabriella", "pass2222"));
        playerService.register(new AuthRequest("aulia", "pass3333"));
        playerService.register(new AuthRequest("baru_daftar", "pass4444"));

        // aulia lulus Day 1 dengan 300 koin
        playerService.saveCompletedDayProgress(
            new SaveProgressRequest("aulia", 1, 300, 300, 5)
        );

        // gabriella lulus Day 1 (100 koin) lalu lulus Day 2 (120 koin)
        playerService.saveCompletedDayProgress(
            new SaveProgressRequest("gabriella", 1, 100, 100, 5)
        );
        PlayerResponse gabyDay2 = playerService.saveCompletedDayProgress(
            new SaveProgressRequest("gabriella", 2, 120, 220, 4)
        );
        assertEquals(3, gabyDay2.getSavedDay());
        assertEquals(220, gabyDay2.getSavedTotalCoins());
        assertEquals(4, gabyDay2.getSavedReputation());
        assertTrue(gabyDay2.isHasSavedGame());
        assertEquals(2, gabyDay2.getHighestDay());
        assertEquals(120, gabyDay2.getHighestDayCoins());

        // alicia lulus Day 2 dengan 160 koin (lebih tinggi dari gabriella di Day 2)
        playerService.saveCompletedDayProgress(
            new SaveProgressRequest("alicia", 2, 160, 250, 5)
        );

        // Leaderboard:
        // #1 alicia (Day 2, 160 koin)
        // #2 gabriella (Day 2, 120 koin)
        // #3 aulia (Day 1, 300 koin)
        // baru_daftar tidak masuk karena belum menyelesaikan hari apa pun
        List<LeaderboardEntryResponse> board = playerService.getLeaderboard(10);
        assertEquals(3, board.size());

        assertEquals(1, board.get(0).getRank());
        assertEquals("alicia", board.get(0).getUsername());
        assertEquals(2, board.get(0).getHighestDay());
        assertEquals(160, board.get(0).getHighestDayCoins());

        assertEquals(2, board.get(1).getRank());
        assertEquals("gabriella", board.get(1).getUsername());
        assertEquals(2, board.get(1).getHighestDay());
        assertEquals(120, board.get(1).getHighestDayCoins());

        assertEquals(3, board.get(2).getRank());
        assertEquals("aulia", board.get(2).getUsername());
        assertEquals(1, board.get(2).getHighestDay());
        assertEquals(300, board.get(2).getHighestDayCoins());
    }

    @Test
    void clearProgressSaatGameOverTidakMenghapusRekorLeaderboard() {
        playerService.register(new AuthRequest("chinthya", "pass5555"));
        playerService.saveCompletedDayProgress(
            new SaveProgressRequest("chinthya", 2, 140, 240, 4)
        );

        // Game Over di Day 3 -> clear save aktif, tapi rekor Day 2 tetap aman
        PlayerResponse afterClear = playerService.clearSavedProgress("chinthya");
        assertFalse(afterClear.isHasSavedGame());
        assertEquals(1, afterClear.getSavedDay());
        assertEquals(2, afterClear.getHighestDay());
        assertEquals(140, afterClear.getHighestDayCoins());

        // Main ulang & lulus Day 2 lagi dengan koin lebih kecil -> tidak menurunkan rekor
        PlayerResponse lowerRun = playerService.saveCompletedDayProgress(
            new SaveProgressRequest("chinthya", 2, 100, 180, 5)
        );
        assertEquals(2, lowerRun.getHighestDay());
        assertEquals(140, lowerRun.getHighestDayCoins());

        // Main ulang & lulus Day 2 dengan koin lebih besar -> rekor meningkat
        PlayerResponse higherRun = playerService.saveCompletedDayProgress(
            new SaveProgressRequest("chinthya", 2, 190, 290, 5)
        );
        assertEquals(2, higherRun.getHighestDay());
        assertEquals(190, higherRun.getHighestDayCoins());
    }
}
