package model;

import java.time.LocalTime;

public class CalismaSaati {
    private int saatId;
    private int doktorId;
    private String gun;
    private LocalTime baslangicSaati;
    private LocalTime bitisSaati;

    public CalismaSaati() {
    }

    public CalismaSaati(int saatId, int doktorId, String gun, LocalTime baslangicSaati, LocalTime bitisSaati) {
        this.saatId = saatId;
        this.doktorId = doktorId;
        this.gun = gun;
        this.baslangicSaati = baslangicSaati;
        this.bitisSaati = bitisSaati;
    }

    public int getSaatId() {
        return saatId;
    }

    public void setSaatId(int saatId) {
        this.saatId = saatId;
    }

    public int getDoktorId() {
        return doktorId;
    }

    public void setDoktorId(int doktorId) {
        this.doktorId = doktorId;
    }

    public String getGun() {
        return gun;
    }

    public void setGun(String gun) {
        this.gun = gun;
    }

    public LocalTime getBaslangicSaati() {
        return baslangicSaati;
    }

    public void setBaslangicSaati(LocalTime baslangicSaati) {
        this.baslangicSaati = baslangicSaati;
    }

    public LocalTime getBitisSaati() {
        return bitisSaati;
    }

    public void setBitisSaati(LocalTime bitisSaati) {
        this.bitisSaati = bitisSaati;
    }
}