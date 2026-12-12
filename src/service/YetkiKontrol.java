package service;

import model.Doktor;
import model.Hasta;
import model.Kullanici;
import model.Personel;
import model.Randevu;

/**
 * Sistemdeki kullanici rollerine gore erisim ve randevu islem yetkilerini kontrol eden yardimci sinif.
 */

public class YetkiKontrol {

    // Kullanicinin personel rolune sahip olup olmadigini dogrular
    public static boolean personelMi(Kullanici k) {
        return k instanceof Personel || (k != null && "PERSONEL".equalsIgnoreCase(k.getRol()));
    }

    // Kullanicinin doktor rolune sahip olup olmadigini dogrular
    public static boolean doktorMu(Kullanici k) {
        return k instanceof Doktor || (k != null && "DOKTOR".equalsIgnoreCase(k.getRol()));
    }

    // Kullanicinin hasta rolune sahip olup olmadigini dogrular
    public static boolean hastaMi(Kullanici k) {
        return k instanceof Hasta || (k != null && "HASTA".equalsIgnoreCase(k.getRol()));
    }

    /**
     * Aktif kullanicinin ilgili randevuyu goruntuleme yetkisi olup olmadigini kontrol eder.
     * Personel tum randevulari, hasta ve doktor ise yalnizca kendilerine ait randevulari gorebilir.
     */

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