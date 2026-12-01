package com.potionrush.core;

import com.potionrush.brewing.Cauldron;
import com.potionrush.brewing.Ingredient;
import com.potionrush.brewing.PotionType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DiscardAndProgressTest {

    @Test
    void buangRamuanMengosongkanTanganTanpaPenaltiDanBisaLanjutMain() {
        GameWorld world = new GameWorld();
        List<GameEvent> events = new ArrayList<>();
        world.addListener(events::add);
        world.mulai();

        int koinAwal = world.getSession().getKoin();
        int reputasiAwal = world.getSession().getReputasi();

        // Racik Healing Potion: DAUN -> KRISTAL
        world.klikBahan(Ingredient.DAUN);
        world.klikKuali(0);
        world.klikBahan(Ingredient.KRISTAL);
        world.klikKuali(0);
        world.klikKuali(0); // mulai mendidih
        world.update(Cauldron.WAKTU_MENDIDIH + 0.1);
        world.klikKuali(0); // ambil ramuan

        assertEquals(PotionType.PENYEMBUH, world.getRamuanDipegang());
        assertTrue(world.isMemegangItem());

        // Sebelum dibuang, klik bahan tidak boleh mengganti bahanDipegang
        world.klikBahan(Ingredient.JAMUR);
        assertNull(world.getBahanDipegang());

        // Buang ramuan yang dipegang
        assertTrue(world.buang());
        assertNull(world.getRamuanDipegang());
        assertFalse(world.isMemegangItem());
        assertEquals(koinAwal, world.getSession().getKoin());
        assertEquals(reputasiAwal, world.getSession().getReputasi());
        assertTrue(events.contains(GameEvent.ITEM_DISCARDED));

        // Setelah dibuang, pemain bisa mengambil bahan lagi tanpa softlock
        world.klikBahan(Ingredient.JAMUR);
        assertEquals(Ingredient.JAMUR, world.getBahanDipegang());
    }

    @Test
    void buangBahanMengosongkanBahanTanpaPenalti() {
        GameWorld world = new GameWorld();
        List<GameEvent> events = new ArrayList<>();
        world.addListener(events::add);
        world.mulai();

        int koinAwal = world.getSession().getKoin();
        int reputasiAwal = world.getSession().getReputasi();

        world.klikBahan(Ingredient.BUNGA);
        assertEquals(Ingredient.BUNGA, world.getBahanDipegang());
        assertTrue(world.isMemegangItem());

        assertTrue(world.buang());
        assertNull(world.getBahanDipegang());
        assertFalse(world.isMemegangItem());
        assertEquals(koinAwal, world.getSession().getKoin());
        assertEquals(reputasiAwal, world.getSession().getReputasi());
        assertTrue(events.contains(GameEvent.ITEM_DISCARDED));
    }

    @Test
    void buangSaatTanganKosongMengembalikanFalse() {
        GameWorld world = new GameWorld();
        List<GameEvent> events = new ArrayList<>();
        world.addListener(events::add);
        world.mulai();

        assertFalse(world.buang());
        assertEquals("Nothing to discard.", world.getPesan());
        assertFalse(events.contains(GameEvent.ITEM_DISCARDED));
    }

    @Test
    void buangDiLuarLayarMainMengembalikanFalse() {
        GameWorld world = new GameWorld();
        assertEquals(ScreenState.MENU, world.getLayar());
        assertFalse(world.buang());
    }

    @Test
    void lanjutkanProgressMemulihkanHariKoinDanReputasi() {
        GameWorld world = new GameWorld();
        world.lanjutkanProgress(3, 250, 4);

        assertEquals(ScreenState.MAIN, world.getLayar());
        assertEquals(3, world.getSession().getHari());
        assertEquals(250, world.getSession().getKoin());
        assertEquals(4, world.getSession().getReputasi());
        assertEquals(0, world.getKoinHariIni());
        assertEquals(120, world.getTargetHari());
    }

    @Test
    void navigasiLeaderboardKembaliKeLayarSebelumnya() {
        GameWorld world = new GameWorld();
        assertEquals(ScreenState.MENU, world.getLayar());

        world.keLeaderboard();
        assertEquals(ScreenState.LEADERBOARD, world.getLayar());

        world.tutupLeaderboard();
        assertEquals(ScreenState.MENU, world.getLayar());
    }
}
