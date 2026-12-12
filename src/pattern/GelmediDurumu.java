package pattern;

import model.Randevu;

public class GelmediDurumu implements RandevuDurumu {
    @Override
    public void onayla(Randevu randevu) {
        throw new IllegalStateException("Gelmedi olarak işaretlenmiş randevu tekrar planlanamaz.");
    }

    @Override
    public void iptalEt(Randevu randevu) {
        throw new IllegalStateException("Gelmedi olarak işaretlenmiş randevu iptal edilemez.");
    }

    @Override
    public void tamamla(Randevu randevu) {
        throw new IllegalStateException("Gelmedi olarak işaretlenmiş randevu tamamlandı yapılamaz.");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu) {
        throw new IllegalStateException("Randevu zaten gelmedi olarak işaretlenmiş durumda.");
    }

    @Override
    public String getDurumAdi() {
        return "Gelmedi";
    }
}