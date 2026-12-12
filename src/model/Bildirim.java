package model;

import java.time.LocalDateTime;

public abstract class Bildirim {
    protected String mesaj;
    protected LocalDateTime tarih;

    public Bildirim(String mesaj) {
        this.mesaj = mesaj;
        this.tarih = LocalDateTime.now();
    }

    public abstract void gonder();

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        this.mesaj = mesaj;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }
}