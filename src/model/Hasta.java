package model;

public class Hasta extends Kullanici {
    private int yas;
    private double kilo;
    private String kanGrubu;

    public Hasta() {
    }

    public Hasta(int id, String ad, String soyad, String tcNo, String telefon, String email, String sifre) {
        super(id, ad, soyad, tcNo, telefon, email, sifre);
    }

    public Hasta(int id, String ad, String soyad, String tcNo, String telefon, String email, String sifre,
                 int yas, double kilo, String kanGrubu) {
        super(id, ad, soyad, tcNo, telefon, email, sifre);
        this.yas = yas;
        this.kilo = kilo;
        this.kanGrubu = kanGrubu;
    }

    public int getYas() {
        return yas;
    }

    public void setYas(int yas) {
        this.yas = yas;
    }

    public double getKilo() {
        return kilo;
    }

    public void setKilo(double kilo) {
        this.kilo = kilo;
    }

    public String getKanGrubu() {
        return kanGrubu;
    }

    public void setKanGrubu(String kanGrubu) {
        this.kanGrubu = kanGrubu;
    }

    @Override
    public String getRol() {
        return "HASTA";
    }
}