package pattern;

import model.Randevu;

public class IptalDurumu implements RandevuDurumu {
    @Override
    public void onayla(Randevu randevu) {
        throw new IllegalStateException("İptal edilmiş bir randevu tekrar planlanamaz.");
    }

    @Override
    public void iptalEt(Randevu randevu) {
        throw new IllegalStateException("Randevu zaten iptal edilmiş durumda.");
    }

    @Override
    public void tamamla(Randevu randevu) {
        throw new IllegalStateException("İptal edilmiş bir randevu tamamlandı olarak işaretlenemez.");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu) {
        throw new IllegalStateException("İptal edilmiş bir randevu için gelmedi durumu seçilemez.");
    }

    @Override
    public String getDurumAdi() {
        return "İptal";
    }
}