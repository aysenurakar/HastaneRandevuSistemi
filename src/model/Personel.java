package model;

public class Personel extends Kullanici {
    public Personel() {
    }

    public Personel(int id, String ad, String soyad, String tcNo, String telefon, String email, String sifre) {
        super(id, ad, soyad, tcNo, telefon, email, sifre);
    }

    @Override
    public String getRol() {
        return "PERSONEL";
    }
}