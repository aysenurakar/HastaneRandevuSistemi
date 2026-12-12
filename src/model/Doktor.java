package model;

public class Doktor extends Kullanici {
    private int doktorId;
    private int bransId;
    private String bransAdi;
    private String poliklinik;

    public Doktor() {
    }

    public Doktor(int id, String ad, String soyad, String tcNo, String telefon, String email, String sifre,
                  int doktorId, int bransId, String bransAdi, String poliklinik) {
        super(id, ad, soyad, tcNo, telefon, email, sifre);
        this.doktorId = doktorId;
        this.bransId = bransId;
        this.bransAdi = bransAdi;
        this.poliklinik = poliklinik;
    }

    @Override
    public String getRol() {
        return "DOKTOR";
    }

    public int getDoktorId() {
        return doktorId;
    }

    public void setDoktorId(int doktorId) {
        this.doktorId = doktorId;
    }

    public int getBransId() {
        return bransId;
    }

    public void setBransId(int bransId) {
        this.bransId = bransId;
    }

    public String getBransAdi() {
        return bransAdi;
    }

    public void setBransAdi(String bransAdi) {
        this.bransAdi = bransAdi;
    }

    public String getPoliklinik() {
        return poliklinik;
    }

    public void setPoliklinik(String poliklinik) {
        this.poliklinik = poliklinik;
    }

    @Override
    public String toString() {
        String bransKismi = (bransAdi != null && !bransAdi.isEmpty()) ? " (" + bransAdi + ")" : "";
        return "Dr. " + ad + " " + soyad + bransKismi;
    }
}