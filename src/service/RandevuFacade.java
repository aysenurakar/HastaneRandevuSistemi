package service;

import dao.BransDAO;
import dao.DoktorDAO;
import dao.KullaniciDAO;
import dao.RandevuDAO;
import model.*;
import pattern.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RandevuFacade {
    private static final int RANDEVU_SURESI_DAKIKA = 20;

    private final KullaniciDAO kullaniciDAO = new KullaniciDAO();
    private final BransDAO bransDAO = new BransDAO();
    private final DoktorDAO doktorDAO = new DoktorDAO();
    private final RandevuDAO randevuDAO = new RandevuDAO();

    public Kullanici girisYap(String email, String sifre) {
        if (email == null || email.trim().isEmpty() || sifre == null || sifre.isEmpty()) {
            throw new IllegalArgumentException("E-posta ve sifre alanlari bos birakilamaz.");
        }
        return kullaniciDAO.girisYap(email, sifre);
    }

    public List<Brans> tumBranslariGetir() {
        return bransDAO.tumBranslariGetir();
    }

    public boolean bransEkle(Kullanici aktifKullanici, String bransAdi) {
        if (!YetkiKontrol.personelMi(aktifKullanici)) {
            throw new SecurityException("Brans ekleme yetkisi yalnizca personele aittir.");
        }
        if (bransAdi == null || bransAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Brans adi bos birakilamaz.");
        }
        return bransDAO.bransEkle(bransAdi);
    }

    public List<Doktor> doktorAra(String kriter, AramaStratejisi strateji) {
        if (strateji == null) {
            strateji = new IsmeGoreArama();
        }
        return strateji.ara(kriter);
    }

    public List<Doktor> tumDoktorlariGetir() {
        return doktorDAO.tumDoktorlariGetir();
    }

    public List<Hasta> hastalariListele(Kullanici aktifKullanici) {
        if (!YetkiKontrol.personelMi(aktifKullanici) && !YetkiKontrol.doktorMu(aktifKullanici)) {
            throw new SecurityException("Hasta listesini goruntuleme yetkiniz yok.");
        }
        return kullaniciDAO.hastalariListele();
    }

    public boolean yeniHastaKaydet(Kullanici aktifKullanici, String ad, String soyad, String tcNo,
                                   String telefon, String email, String sifre) {
        if (!YetkiKontrol.personelMi(aktifKullanici)) {
            throw new SecurityException("Yeni hasta kaydi olusturma yetkisi personele aittir.");
        }
        zorunluAlanlariDogrula(ad, soyad, tcNo, telefon, email, sifre);

        Hasta hasta = new Hasta(0, ad, soyad, tcNo, telefon, email, sifre);
        return kullaniciDAO.kullaniciEkle(hasta, "HASTA") > 0;
    }

    public boolean yeniDoktorKaydet(Kullanici aktifKullanici, String ad, String soyad, String tcNo,
                                    String telefon, String email, String sifre,
                                    int bransId, String poliklinik) {
        if (!YetkiKontrol.personelMi(aktifKullanici)) {
            throw new SecurityException("Yeni doktor kaydi olusturma yetkisi personele aittir.");
        }
        zorunluAlanlariDogrula(ad, soyad, tcNo, telefon, email, sifre);
        if (bransId <= 0 || poliklinik == null || poliklinik.trim().isEmpty()) {
            throw new IllegalArgumentException("Brans ve poliklinik bilgisi zorunludur.");
        }

        Doktor doktor = new Doktor();
        doktor.setAd(ad);
        doktor.setSoyad(soyad);
        doktor.setTcNo(tcNo);
        doktor.setTelefon(telefon);
        doktor.setEmail(email);
        doktor.setSifre(sifre);

        int kullaniciId = kullaniciDAO.kullaniciEkle(doktor, "DOKTOR");
        if (kullaniciId <= 0) {
            return false;
        }
        return doktorDAO.doktorKaydiEkle(kullaniciId, bransId, poliklinik) > 0;
    }

    public boolean calismaSaatiEkle(Kullanici aktifKullanici, int doktorId, String gun,
                                    LocalTime baslangic, LocalTime bitis) {
        if (!YetkiKontrol.personelMi(aktifKullanici) && !YetkiKontrol.doktorMu(aktifKullanici)) {
            throw new SecurityException("Calisma saati tanimlama yetkiniz yok.");
        }
        if (aktifKullanici instanceof Doktor d && d.getDoktorId() != doktorId) {
            throw new SecurityException("Doktor yalnizca kendi calisma saatini duzenleyebilir.");
        }
        if (gun == null || gun.trim().isEmpty() || baslangic == null || bitis == null) {
            throw new IllegalArgumentException("Gun, baslangic ve bitis saati zorunludur.");
        }
        if (!bitis.isAfter(baslangic)) {
            throw new IllegalArgumentException("Bitis saati baslangic saatinden sonra olmalidir.");
        }
        return doktorDAO.calismaSaatiEkle(doktorId, gun, baslangic, bitis);
    }

    public List<CalismaSaati> calismaSaatleriniGetir(int doktorId) {
        return doktorDAO.calismaSaatleriniGetir(doktorId);
    }

    public List<LocalTime> musaitSaatleriGetir(int doktorId, LocalDate tarih) {
        LocalDate bugun = LocalDate.now();
        LocalDate sonTarih = bugun.plusMonths(1);
        if (tarih == null || tarih.isBefore(bugun) || tarih.isAfter(sonTarih)) {
            return new ArrayList<>();
        }

        String gunTurkce = gunuTurkceyeCevir(tarih.getDayOfWeek());
        List<CalismaSaati> saatler = doktorDAO.calismaSaatleriniGetir(doktorId);
        List<LocalTime> uygunDilimler = new ArrayList<>();

        for (CalismaSaati cs : saatler) {
            if (cs.getGun().equalsIgnoreCase(gunTurkce)) {
                LocalTime slot = cs.getBaslangicSaati();
                while (!slot.plusMinutes(RANDEVU_SURESI_DAKIKA).isAfter(cs.getBitisSaati())) {
                    boolean gecmisSaatMi = tarih.equals(bugun) && !slot.isAfter(LocalTime.now());
                    boolean doluMu = randevuDAO.cakismaVarMi(doktorId, tarih, slot, null);
                    if (!gecmisSaatMi && !doluMu) {
                        uygunDilimler.add(slot);
                    }
                    slot = slot.plusMinutes(RANDEVU_SURESI_DAKIKA);
                }
            }
        }
        return uygunDilimler;
    }

    public boolean randevuOlustur(Kullanici aktifKullanici, int hastaId, int doktorId,
                                  LocalDate tarih, LocalTime saat) {
        if (aktifKullanici == null) {
            throw new SecurityException("Oturum bulunamadi.");
        }
        if (YetkiKontrol.hastaMi(aktifKullanici) && aktifKullanici.getId() != hastaId) {
            throw new SecurityException("Hasta yalnizca kendi adina randevu olusturabilir.");
        }
        if (tarih == null || saat == null) {
            throw new IllegalArgumentException("Randevu tarihi ve saati secilmelidir.");
        }

        LocalDate bugun = LocalDate.now();
        LocalDate sonTarih = bugun.plusMonths(1);
        if (tarih.isBefore(bugun)) {
            throw new IllegalArgumentException("Gecmis bir tarihe randevu olusturulamaz.");
        }
        if (tarih.isAfter(sonTarih)) {
            throw new IllegalArgumentException(
                    "Randevu tarihi en fazla 1 ay sonrası (" + sonTarih + ") olabilir."
            );
        }
        if (tarih.equals(bugun) && !saat.isAfter(LocalTime.now())) {
            throw new IllegalArgumentException("Gecmis bir saate randevu olusturulamaz.");
        }

        List<LocalTime> musaitSaatler = musaitSaatleriGetir(doktorId, tarih);
        if (!musaitSaatler.contains(saat)) {
            throw new IllegalStateException("Secilen tarih ve saat doktorun calisma takvimine uygun veya musait degil.");
        }
        if (randevuDAO.cakismaVarMi(doktorId, tarih, saat, null)) {
            throw new IllegalStateException("Secilen tarih ve saatte doktorun baska bir aktif randevusu var.");
        }

        Randevu yeni = new Randevu();
        yeni.setHastaId(hastaId);
        yeni.setDoktorId(doktorId);
        yeni.setTarih(tarih);
        yeni.setSaat(saat);
        yeni.setDurum("Planlandı");

        int olusanId = randevuDAO.randevuOlustur(yeni);
        if (olusanId > 0) {
            Randevu tamKayit = randevuDAO.randevuGetirById(olusanId);
            RandevuYoneticisi.getInstance().bildir(tamKayit != null ? tamKayit : yeni);
            return true;
        }
        return false;
    }

    public boolean randevuIptalEt(Kullanici aktifKullanici, int randevuId) {
        Randevu randevu = randevuDAO.randevuGetirById(randevuId);
        if (randevu == null) {
            throw new IllegalArgumentException("Randevu bulunamadi.");
        }
        if (!YetkiKontrol.randevuGorebilirMi(aktifKullanici, randevu)) {
            throw new SecurityException("Bu randevuyu iptal etme yetkiniz yok.");
        }

        RandevuDurumu mevcutDurum = durumNesnesiOlustur(randevu.getDurum());
        mevcutDurum.iptalEt(randevu);

        boolean guncellendi = randevuDAO.randevuGuncelle(randevu);
        if (guncellendi) {
            RandevuYoneticisi.getInstance().bildir(randevu);
        }
        return guncellendi;
    }

    public boolean randevuSaatGuncelle(Kullanici aktifKullanici, int randevuId,
                                       LocalDate yeniTarih, LocalTime yeniSaat) {
        Randevu randevu = randevuDAO.randevuGetirById(randevuId);
        if (randevu == null) {
            throw new IllegalArgumentException("Randevu bulunamadi.");
        }
        if (!YetkiKontrol.randevuGorebilirMi(aktifKullanici, randevu)) {
            throw new SecurityException("Bu randevuyu guncelleme yetkiniz yok.");
        }
        if (!"Planlandı".equalsIgnoreCase(randevu.getDurum())) {
            throw new IllegalStateException("Yalnizca Planlandı durumundaki randevularin saati guncellenebilir.");
        }

        LocalDate bugun = LocalDate.now();
        LocalDate sonTarih = bugun.plusMonths(1);
        if (yeniTarih == null || yeniSaat == null || yeniTarih.isBefore(bugun)) {
            throw new IllegalArgumentException("Gecerli bir ileri tarih ve saat seciniz.");
        }
        if (yeniTarih.isAfter(sonTarih)) {
            throw new IllegalArgumentException(
                    "Yeni tarih en fazla 1 ay sonrası (" + sonTarih + ") olabilir."
            );
        }

        List<LocalTime> musaitSaatler = musaitSaatleriGetir(randevu.getDoktorId(), yeniTarih);
        boolean ayniSlotMu = randevu.getTarih().equals(yeniTarih) && randevu.getSaat().equals(yeniSaat);
        if (!ayniSlotMu && !musaitSaatler.contains(yeniSaat)) {
            throw new IllegalStateException("Secilen yeni saat doktorun calisma takviminde musait degil.");
        }
        if (randevuDAO.cakismaVarMi(randevu.getDoktorId(), yeniTarih, yeniSaat, randevuId)) {
            throw new IllegalStateException("Secilen yeni saatte cakisan randevu bulunuyor.");
        }

        randevu.setTarih(yeniTarih);
        randevu.setSaat(yeniSaat);

        boolean guncellendi = randevuDAO.randevuGuncelle(randevu);
        if (guncellendi) {
            RandevuYoneticisi.getInstance().bildir(randevu);
        }
        return guncellendi;
    }

    public boolean randevuDurumVeNotGuncelle(Kullanici aktifKullanici, int randevuId,
                                             String yeniDurumAdi, String muayeneNotu) {
        Randevu randevu = randevuDAO.randevuGetirById(randevuId);
        if (randevu == null) {
            throw new IllegalArgumentException("Randevu bulunamadi.");
        }
        if (!YetkiKontrol.randevuDurumDegistirebilirMi(aktifKullanici, randevu)) {
            throw new SecurityException("Randevu durumunu guncelleme yetkiniz yok.");
        }
        if (yeniDurumAdi == null || yeniDurumAdi.isBlank()) {
            throw new IllegalArgumentException("Gecersiz randevu durumu.");
        }

        String mevcutDurumAdi = randevu.getDurum();
        boolean durumDegisiyorMu = !yeniDurumAdi.equalsIgnoreCase(mevcutDurumAdi);

        if (durumDegisiyorMu) {
            RandevuDurumu mevcutDurum = durumNesnesiOlustur(mevcutDurumAdi);
            switch (yeniDurumAdi) {
                case "Planlandı" -> mevcutDurum.onayla(randevu);
                case "Tamamlandı" -> mevcutDurum.tamamla(randevu);
                case "Gelmedi" -> mevcutDurum.gelmediIsaretle(randevu);
                case "İptal" -> mevcutDurum.iptalEt(randevu);
                default -> throw new IllegalArgumentException("Gecersiz randevu durumu: " + yeniDurumAdi);
            }
        } else {
            // Durum aynıysa mevcut durum nesnesini doğrula (geçersiz string ise hata fırlatır)
            durumNesnesiOlustur(yeniDurumAdi);
        }

        if (muayeneNotu != null) {
            randevu.setMuayeneNotu(muayeneNotu.trim());
        }

        boolean guncellendi = randevuDAO.randevuGuncelle(randevu);
        if (guncellendi) {
            RandevuYoneticisi.getInstance().bildir(randevu);
        }
        return guncellendi;
    }

    public boolean randevuSil(Kullanici aktifKullanici, int randevuId) {
        if (!YetkiKontrol.personelMi(aktifKullanici)) {
            throw new SecurityException("Randevu silme yetkisi yalnizca personele aittir.");
        }
        return randevuDAO.randevuSil(randevuId);
    }

    public List<Randevu> kullanicininRandevulari(Kullanici aktifKullanici) {
        if (aktifKullanici == null) {
            return new ArrayList<>();
        }
        if (YetkiKontrol.personelMi(aktifKullanici)) {
            return randevuDAO.tumRandevulariGetir();
        }
        if (YetkiKontrol.hastaMi(aktifKullanici)) {
            return randevuDAO.hastaninRandevulari(aktifKullanici.getId());
        }
        if (YetkiKontrol.doktorMu(aktifKullanici) && aktifKullanici instanceof Doktor doktor) {
            return randevuDAO.doktorunRandevulari(doktor.getDoktorId());
        }
        return new ArrayList<>();
    }

    public boolean profilGuncelle(Kullanici aktifKullanici, String ad, String soyad, String telefon, String email) {
        if (aktifKullanici == null) {
            throw new SecurityException("Oturum bulunamadi.");
        }
        if (ad == null || ad.trim().isEmpty() || soyad == null || soyad.trim().isEmpty()
                || telefon == null || telefon.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad, soyad, telefon ve e-posta alanlari bos birakilamaz.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Gecerli bir e-posta adresi giriniz.");
        }

        boolean guncellendi = kullaniciDAO.profilGuncelle(aktifKullanici.getId(), ad, soyad, telefon, email);
        if (guncellendi) {
            aktifKullanici.setAd(ad.trim());
            aktifKullanici.setSoyad(soyad.trim());
            aktifKullanici.setTelefon(telefon.trim());
            aktifKullanici.setEmail(email.trim());
        }
        return guncellendi;
    }

    public boolean hastaProfilGuncelle(Hasta aktifHasta, String ad, String soyad, String telefon, String email,
                                       int yas, double kilo, String kanGrubu) {
        if (aktifHasta == null) {
            throw new SecurityException("Oturum bulunamadi.");
        }
        if (ad == null || ad.trim().isEmpty() || soyad == null || soyad.trim().isEmpty()
                || telefon == null || telefon.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad, soyad, telefon ve e-posta alanlari bos birakilamaz.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Gecerli bir e-posta adresi giriniz.");
        }
        if (yas <= 0 || yas > 120) {
            throw new IllegalArgumentException("Yas 1 ile 120 arasinda olmalidir.");
        }
        if (kilo <= 0 || kilo > 400) {
            throw new IllegalArgumentException("Kilo 0'dan buyuk ve gecerli bir deger olmalidir.");
        }
        if (kanGrubu == null || kanGrubu.trim().isEmpty()) {
            throw new IllegalArgumentException("Kan grubu secilmelidir.");
        }

        String temizKan = kanGrubu.trim();
        boolean guncellendi = kullaniciDAO.hastaProfilGuncelle(
                aktifHasta.getId(), ad, soyad, telefon, email, yas, kilo, temizKan
        );
        if (guncellendi) {
            aktifHasta.setAd(ad.trim());
            aktifHasta.setSoyad(soyad.trim());
            aktifHasta.setTelefon(telefon.trim());
            aktifHasta.setEmail(email.trim());
            aktifHasta.setYas(yas);
            aktifHasta.setKilo(kilo);
            aktifHasta.setKanGrubu(temizKan);
        }
        return guncellendi;
    }

    private RandevuDurumu durumNesnesiOlustur(String durumAdi) {
        if (durumAdi == null) {
            return new PlanlandiDurumu();
        }
        return switch (durumAdi.trim()) {
            case "Planlandı" -> new PlanlandiDurumu();
            case "Tamamlandı" -> new TamamlandiDurumu();
            case "İptal" -> new IptalDurumu();
            case "Gelmedi" -> new GelmediDurumu();
            default -> throw new IllegalArgumentException("Bilinmeyen randevu durumu: " + durumAdi);
        };
    }

    private void zorunluAlanlariDogrula(String ad, String soyad, String tcNo,
                                        String telefon, String email, String sifre) {
        if (ad == null || ad.trim().isEmpty() || soyad == null || soyad.trim().isEmpty()
                || tcNo == null || tcNo.trim().isEmpty() || telefon == null || telefon.trim().isEmpty()
                || email == null || email.trim().isEmpty() || sifre == null || sifre.isEmpty()) {
            throw new IllegalArgumentException("Zorunlu alanlar (Ad, Soyad, TC No, Telefon, E-posta, Sifre) bos birakilamaz.");
        }
        if (!tcNo.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("TC Kimlik No 11 haneli rakamlardan olusmalidir.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Gecerli bir e-posta adresi giriniz.");
        }
    }

    private String gunuTurkceyeCevir(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> "Pazartesi";
            case TUESDAY -> "Salı";
            case WEDNESDAY -> "Çarşamba";
            case THURSDAY -> "Perşembe";
            case FRIDAY -> "Cuma";
            case SATURDAY -> "Cumartesi";
            case SUNDAY -> "Pazar";
        };
    }

    public boolean hastaSil(Kullanici aktifKullanici, int hastaId) {
        if (!YetkiKontrol.personelMi(aktifKullanici)) {
            throw new SecurityException("Hasta kaydi silme yetkisi yalnizca personele aittir.");
        }
        if (hastaId <= 0) {
            throw new IllegalArgumentException("Gecerli bir hasta kaydi secilmelidir.");
        }
        return kullaniciDAO.kullaniciSil(hastaId);
    }

    public boolean calismaSaatiSil(Kullanici aktifKullanici, int saatId) {
        if (!YetkiKontrol.doktorMu(aktifKullanici) || !(aktifKullanici instanceof Doktor doktor)) {
            throw new SecurityException("Calisma saati silme yetkisi yalnizca doktorlara aittir.");
        }
        if (saatId <= 0) {
            throw new IllegalArgumentException("Gecerli bir calisma saati secilmelidir.");
        }
        boolean kendiSaatiMi = doktorDAO.calismaSaatleriniGetir(doktor.getDoktorId())
                .stream()
                .anyMatch(cs -> cs.getSaatId() == saatId);
        if (!kendiSaatiMi) {
            throw new SecurityException("Yalnizca kendi calisma saatinizi silebilirsiniz.");
        }
        return doktorDAO.calismaSaatiSil(saatId);
    }
}