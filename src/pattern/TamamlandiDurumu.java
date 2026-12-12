package pattern;

import model.Randevu;

public class TamamlandiDurumu implements RandevuDurumu {
    @Override
    public void onayla(Randevu randevu) {
        throw new IllegalStateException("Tamamlanmış bir randevu tekrar planlanamaz.");
    }

    @Override
    public void iptalEt(Randevu randevu) {
        throw new IllegalStateException("Tamamlanmış bir randevu iptal edilemez.");
    }

    @Override
    public void tamamla(Randevu randevu) {
        throw new IllegalStateException("Tamamlanmış bir randevu tekrar tamamlandı olarak işaretlenemez.");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu) {
        throw new IllegalStateException("Tamamlanmış bir randevu gelmedi olarak işaretlenemez.");
    }

    @Override
    public String getDurumAdi() {
        return "Tamamlandı";
    }
}