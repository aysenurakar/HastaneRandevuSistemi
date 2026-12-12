package service;

import model.Doktor;
import model.Hasta;
import model.Kullanici;
import model.Personel;
import model.Randevu;

public class YetkiKontrol {

    public static boolean personelMi(Kullanici k) {
        return k instanceof Personel || (k != null && "PERSONEL".equalsIgnoreCase(k.getRol()));
    }

    public static boolean doktorMu(Kullanici k) {
        return k instanceof Doktor || (k != null && "DOKTOR".equalsIgnoreCase(k.getRol()));
    }

    public static boolean hastaMi(Kullanici k) {
        return k instanceof Hasta || (k != null && "HASTA".equalsIgnoreCase(k.getRol()));
    }

    public static boolean randevuGorebilirMi(Kullanici aktifKullanici, Randevu randevu) {
        if (aktifKullanici == null || randevu == null) {
            return false;
        }
        if (personelMi(aktifKullanici)) {
            return true;
        }
        if (hastaMi(aktifKullanici)) {
            return randevu.getHastaId() == aktifKullanici.getId();
        }
        if (doktorMu(aktifKullanici) && aktifKullanici instanceof Doktor doktor) {
            return randevu.getDoktorId() == doktor.getDoktorId();
        }
        return false;
    }

    public static boolean randevuDurumDegistirebilirMi(Kullanici aktifKullanici, Randevu randevu) {
        if (aktifKullanici == null || randevu == null) {
            return false;
        }
        if (personelMi(aktifKullanici)) {
            return true;
        }
        if (doktorMu(aktifKullanici) && aktifKullanici instanceof Doktor doktor) {
            return randevu.getDoktorId() == doktor.getDoktorId();
        }
        return false;
    }
}