
package com.potionrush.customer;

public class DailyPatience implements PatienceStrategy {

    public static final double DAILY_INCREASE = 0.10;
    public static final double MAX_SPEED = 1.6;

    private PatienceStrategy strategiDasar;
    private double kecepatan;

    public DailyPatience(PatienceStrategy strategiDasar, int hari) {
        this.strategiDasar = strategiDasar;

        kecepatan = 1 + DAILY_INCREASE * (hari - 1);

        if (kecepatan > MAX_SPEED) {
            kecepatan = MAX_SPEED;
        }
    }

    @Override
    public double getKesabaranAwal() {
        return strategiDasar.getKesabaranAwal();
    }

    @Override
    public double kurangi(double sisaKesabaran, double detik) {
        double detikTerasa = detik * kecepatan;
        return strategiDasar.kurangi(sisaKesabaran, detikTerasa);
    }

    public double getKecepatan() {
        return kecepatan;
    }
}
