package pattern;

import model.Doktor;
import model.Hasta;
import model.Kullanici;
import model.Personel;

public class KullaniciFactory {

    public static Kullanici kullaniciOlustur(String rol) {
        if (rol == null) {
            throw new IllegalArgumentException("Kullanici rolu bos olamaz.");
        }

        switch (rol.trim().toUpperCase()) {
            case "HASTA":
                return new Hasta();
            case "DOKTOR":
                return new Doktor();
            case "PERSONEL":
                return new Personel();
            default:
                throw new IllegalArgumentException("Gecersiz kullanici rolu: " + rol);
        }
    }
}