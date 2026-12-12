package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Randevu {
    private int randevuId;
    private int hastaId;
    private String hastaAdSoyad;
    private int doktorId;
    private String doktorAdSoyad;
    private String bransAdi;
    private LocalDate tarih;
    private LocalTime saat;
    private String durum;
    private String muayeneNotu;

    public Randevu() {
        this.durum = "Planlandı";
    }

    public Randevu(int randevuId, int hastaId, int doktorId, LocalDate tarih, LocalTime saat, String durum, String muayeneNotu) {
        this.randevuId = randevuId;
        this.hastaId = hastaId;
        this.doktorId = doktorId;
        this.tarih = tarih;
        this.saat = saat;
        this.durum = durum;
        this.muayeneNotu = muayeneNotu;
    }

    public int getRandevuId() {
        return randevuId;
    }

    public void setRandevuId(int randevuId) {
        this.randevuId = randevuId;
    }

    public int getHastaId() {
        return hastaId;
    }

    public void setHastaId(int hastaId) {
        this.hastaId = hastaId;
    }

    public String getHastaAdSoyad() {
        return hastaAdSoyad;
    }

    public void setHastaAdSoyad(String hastaAdSoyad) {
        this.hastaAdSoyad = hastaAdSoyad;
    }

    public int getDoktorId() {
        return doktorId;
    }

    public void setDoktorId(int doktorId) {
        this.doktorId = doktorId;
    }

    public String getDoktorAdSoyad() {
        return doktorAdSoyad;
    }

    public void setDoktorAdSoyad(String doktorAdSoyad) {
        this.doktorAdSoyad = doktorAdSoyad;
    }

    public String getBransAdi() {
        return bransAdi;
    }

    public void setBransAdi(String bransAdi) {
        this.bransAdi = bransAdi;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }

    public LocalTime getSaat() {
        return saat;
    }

    public void setSaat(LocalTime saat) {
        this.saat = saat;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getMuayeneNotu() {
        return muayeneNotu;
    }

    public void setMuayeneNotu(String muayeneNotu) {
        this.muayeneNotu = muayeneNotu;
    }
}