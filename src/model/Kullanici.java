package model;

public abstract class Kullanici {
    protected int id;
    protected String ad;
    protected String soyad;
    protected String tcNo;
    protected String telefon;
    protected String email;
    protected String sifre;

    public Kullanici() {
    }

    public Kullanici(int id, String ad, String soyad, String tcNo, String telefon, String email, String sifre) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.tcNo = tcNo;
        this.telefon = telefon;
        this.email = email;
        this.sifre = sifre;
    }

    public boolean girisYap(String girilenEmail, String girilenSifre) {
        return this.email != null && this.sifre != null
                && this.email.equalsIgnoreCase(girilenEmail)
                && this.sifre.equals(girilenSifre);
    }

    public abstract String getRol();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTcNo() {
        return tcNo;
    }

    public void setTcNo(String tcNo) {
        this.tcNo = tcNo;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }
}