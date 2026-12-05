package com.potionrush.core;

import com.potionrush.brewing.AddIngredientCommand;
import com.potionrush.brewing.Cauldron;
import com.potionrush.brewing.CauldronState;
import com.potionrush.brewing.CommandHistory;
import com.potionrush.brewing.Ingredient;
import com.potionrush.brewing.PotionType;
import com.potionrush.customer.Customer;
import com.potionrush.customer.CustomerFactory;
import com.potionrush.customer.CustomerState;
import com.potionrush.ui.DisplayName;

import java.util.ArrayList;
import java.util.Random;

public class GameWorld {

    public static final double DURASI_HARI = 120;
    public static final double JEDA_PETUALANG = 12;
    public static final double MIN_ARRIVAL_INTERVAL = 6;
    public static final double EMPTY_QUEUE_DELAY = 2;
    public static final int MAKS_PETUALANG = 3;

    private GameSession session = new GameSession();
    private ArrayList<Customer> daftarPetualang = new ArrayList<>();
    private ArrayList<Cauldron> daftarKuali = new ArrayList<>();
    private CommandHistory riwayat = new CommandHistory();
    private ArrayList<GameEventListener> listeners = new ArrayList<>();
    private Random acak = new Random();

    private ScreenState layar = ScreenState.MENU;
    private ScreenState layarSebelumLeaderboard = ScreenState.MENU;

    private double sisaWaktuHari = DURASI_HARI;
    private double waktuPetualangBerikutnya = 1;

    private int koinHariIni = 0;
    private int dilayaniHariIni = 0;
    private int pergiHariIni = 0;
    private String alasanGameOver = "";

    private Ingredient bahanDipegang = null;
    private PotionType ramuanDipegang = null;
    private String pesan = "";

    public GameWorld() {
        daftarKuali.add(new Cauldron());
        daftarKuali.add(new Cauldron());
    }

    // Observer

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onGameEvent(event);
        }
    }

    // Perpindahan layar

    public void mulai() {
        session = new GameSession();
        siapkanHari();
        layar = ScreenState.MAIN;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void lanjutkanProgress(int hari, int koin, int reputasi) {
        session = new GameSession(hari, koin, reputasi);
        siapkanHari();
        layar = ScreenState.MAIN;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void lanjutHari() {
        if (layar != ScreenState.RINGKASAN) {
            return;
        }

        session.lanjutHari();
        siapkanHari();
        layar = ScreenState.MAIN;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void keMenu() {
        layar = ScreenState.MENU;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void jeda() {
        if (layar != ScreenState.MAIN) {
            return;
        }

        layar = ScreenState.PAUSE;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void lanjutkan() {
        if (layar != ScreenState.PAUSE) {
            return;
        }

        layar = ScreenState.MAIN;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void keLogin() {
        layar = ScreenState.LOGIN;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void keLeaderboard() {
        if (layar != ScreenState.LEADERBOARD) {
            layarSebelumLeaderboard = layar;
        }
        layar = ScreenState.LEADERBOARD;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    public void tutupLeaderboard() {
        layar = layarSebelumLeaderboard;
        notifyListeners(GameEvent.BUTTON_CLICKED);
    }

    private void siapkanHari() {
        daftarPetualang.clear();

        for (Cauldron kuali : daftarKuali) {
            kuali.reset();
        }

        riwayat.hapusSemua();

        sisaWaktuHari = DURASI_HARI;
        waktuPetualangBerikutnya = 1;
        koinHariIni = 0;
        dilayaniHariIni = 0;
        pergiHariIni = 0;
        bahanDipegang = null;
        ramuanDipegang = null;

        pesan = "Day " + session.getHari() + " begins. Target: "
            + getTargetHari() + " coins.";
    }

    public double getArrivalInterval() {
        double interval = JEDA_PETUALANG - (session.getHari() - 1);
        return Math.max(MIN_ARRIVAL_INTERVAL, interval);
    }

    public int getTargetHari() {
        return 80 + 20 * (session.getHari() - 1);
    }

    // Game loop

    public void update(double dt) {
        if (layar != ScreenState.MAIN) {
            return;
        }

        kurangiWaktuHari(dt);

        if (layar != ScreenState.MAIN) {
            return;
        }

        datangkanPetualang(dt);
        kurangiKesabaranPetualang(dt);
        updateKuali(dt);
        cekKalah();
    }

    private void kurangiWaktuHari(double dt) {
        sisaWaktuHari = sisaWaktuHari - dt;

        if (sisaWaktuHari <= 0) {
            sisaWaktuHari = 0;
            akhiriHari();
        }
    }

    private void datangkanPetualang(double dt) {
        if (daftarPetualang.isEmpty()
            && waktuPetualangBerikutnya > EMPTY_QUEUE_DELAY) {
            waktuPetualangBerikutnya = EMPTY_QUEUE_DELAY;
        }

        waktuPetualangBerikutnya = waktuPetualangBerikutnya - dt;

        if (waktuPetualangBerikutnya <= 0
            && daftarPetualang.size() < MAKS_PETUALANG) {
            Customer petualangBaru =
                CustomerFactory.buatAcak(acak, session.getHari());

            daftarPetualang.add(petualangBaru);
            notifyListeners(GameEvent.CUSTOMER_ARRIVED);

            waktuPetualangBerikutnya = getArrivalInterval();
        }
    }

    private void kurangiKesabaranPetualang(double dt) {
        for (int i = daftarPetualang.size() - 1; i >= 0; i--) {
            Customer petualang = daftarPetualang.get(i);

            petualang.kurangiKesabaran(dt);

            if (petualang.getStatus() == CustomerState.PERGI) {
                daftarPetualang.remove(i);
                session.kurangiReputasi();
                pergiHariIni++;

                pesan = "The " + petualang.getJenis()
                    + " left after waiting too long.";

                notifyListeners(GameEvent.CUSTOMER_LEFT);
            }
        }
    }

    private void updateKuali(double dt) {
        for (Cauldron kuali : daftarKuali) {
            CauldronState statusSebelum = kuali.getStatus();

            kuali.update(dt);

            if (statusSebelum == CauldronState.MENDIDIH
                && kuali.getStatus() == CauldronState.SIAP) {
                notifyListeners(GameEvent.POTION_READY);
            }
        }
    }

    private void cekKalah() {
        if (session.isKalah()) {
            alasanGameOver = "Your shop's reputation ran out.";
            layar = ScreenState.GAME_OVER;

            notifyListeners(GameEvent.GAME_OVER);
        }
    }

    private void akhiriHari() {
        if (koinHariIni >= getTargetHari()) {
            layar = ScreenState.RINGKASAN;

            notifyListeners(GameEvent.DAY_COMPLETE);
        } else {
            alasanGameOver = "You didn't reach today's coin target.";
            layar = ScreenState.GAME_OVER;

            notifyListeners(GameEvent.GAME_OVER);
        }
    }

    // Aksi pemain

    public void klikBahan(Ingredient bahan) {
        if (layar != ScreenState.MAIN) {
            return;
        }

        if (ramuanDipegang != null) {
            pesan = "Serve or discard the potion you're holding first.";
            return;
        }

        bahanDipegang = bahan;
        pesan = "Holding " + DisplayName.bahan(bahan)
            + ". Click a cauldron to add it.";

        notifyListeners(GameEvent.INGREDIENT_PICKED);
    }

    public void klikKuali(int nomorKuali) {
        if (layar != ScreenState.MAIN) {
            return;
        }

        Cauldron kuali = daftarKuali.get(nomorKuali);

        if (bahanDipegang != null) {
            if (kuali.getStatus() == CauldronState.MENDIDIH) {
                pesan = "Cauldron " + (nomorKuali + 1)
                    + " is still boiling. Use another cauldron.";

                notifyListeners(GameEvent.MISTAKE);
                return;
            }

            if (kuali.getStatus() == CauldronState.SIAP) {
                pesan = "Cauldron " + (nomorKuali + 1)
                    + " has a finished potion. Discard the ingredient first to take it.";

                notifyListeners(GameEvent.MISTAKE);
                return;
            }

            riwayat.jalankan(
                new AddIngredientCommand(kuali, bahanDipegang)
            );

            bahanDipegang = null;
            pesan = "Ingredient added. Click the cauldron again to boil it.";

            notifyListeners(GameEvent.INGREDIENT_ADDED);

        } else if (kuali.getStatus() == CauldronState.DIISI) {
            kuali.mulaiMendidih();
            pesan = "Cauldron " + (nomorKuali + 1) + " is boiling.";

            notifyListeners(GameEvent.BOILING_STARTED);

        } else if (kuali.getStatus() == CauldronState.SIAP
            && ramuanDipegang == null) {

            PotionType hasil = kuali.ambilRamuan();

            if (hasil == null) {
                pesan = "The potion failed because the order was wrong. "
                    + "It was thrown away.";

                notifyListeners(GameEvent.MISTAKE);

            } else {
                ramuanDipegang = hasil;
                pesan = "Holding " + DisplayName.ramuan(hasil)
                    + ". Click the adventurer who ordered it.";
            }
        }
    }

    public void klikPetualang(int nomorPetualang) {
        if (layar != ScreenState.MAIN) {
            return;
        }

        if (ramuanDipegang == null) {
            return;
        }

        if (nomorPetualang >= daftarPetualang.size()) {
            return;
        }

        Customer petualang = daftarPetualang.get(nomorPetualang);
        int bayaran = petualang.hitungBayaran();

        if (petualang.layani(ramuanDipegang)) {
            session.tambahKoin(bayaran);
            koinHariIni = koinHariIni + bayaran;
            dilayaniHariIni++;

            daftarPetualang.remove(nomorPetualang);
            ramuanDipegang = null;

            pesan = "The " + petualang.getJenis()
                + " paid " + bayaran + " coins.";

            notifyListeners(GameEvent.CUSTOMER_SERVED);

        } else {
            pesan = "Wrong potion! The " + petualang.getJenis()
                + " ordered "
                + DisplayName.ramuan(petualang.getPesanan()) + ".";

            notifyListeners(GameEvent.MISTAKE);
        }
    }

    public void undo() {
        if (layar != ScreenState.MAIN) {
            return;
        }

        boolean berhasil = riwayat.undo();

        if (berhasil) {
            pesan = "Last ingredient removed.";

            notifyListeners(GameEvent.INGREDIENT_REMOVED);
        } else {
            pesan = "Nothing to undo.";
        }
    }

    public boolean buang() {
        if (layar != ScreenState.MAIN) {
            return false;
        }

        if (ramuanDipegang != null) {
            String nama = DisplayName.ramuan(ramuanDipegang);
            ramuanDipegang = null;
            pesan = "Discarded " + nama + ".";

            notifyListeners(GameEvent.ITEM_DISCARDED);
            return true;
        }

        if (bahanDipegang != null) {
            String nama = DisplayName.bahan(bahanDipegang);
            bahanDipegang = null;
            pesan = "Discarded " + nama + ".";

            notifyListeners(GameEvent.ITEM_DISCARDED);
            return true;
        }

        pesan = "Nothing to discard.";
        return false;
    }

    public boolean isMemegangItem() {
        return ramuanDipegang != null || bahanDipegang != null;
    }

    // Getter

    public ScreenState getLayar() {
        return layar;
    }

    public GameSession getSession() {
        return session;
    }

    public ArrayList<Customer> getPetualang() {
        return daftarPetualang;
    }

    public ArrayList<Cauldron> getKuali() {
        return daftarKuali;
    }

    public double getSisaWaktuHari() {
        return sisaWaktuHari;
    }

    public int getKoinHariIni() {
        return koinHariIni;
    }

    public int getDilayaniHariIni() {
        return dilayaniHariIni;
    }

    public int getPergiHariIni() {
        return pergiHariIni;
    }

    public String getAlasanGameOver() {
        return alasanGameOver;
    }

    public Ingredient getBahanDipegang() {
        return bahanDipegang;
    }

    public PotionType getRamuanDipegang() {
        return ramuanDipegang;
    }

    public String getPesan() {
        return pesan;
    }
}
