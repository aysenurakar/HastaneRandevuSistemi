package pattern;

import model.Randevu;

public class PlanlandiDurumu implements RandevuDurumu {
    @Override
    public void onayla(Randevu randevu) {
        randevu.setDurum(getDurumAdi());
    }

    @Override
    public void iptalEt(Randevu randevu) {
        randevu.setDurum("İptal");
    }

    @Override
    public void tamamla(Randevu randevu) {
        randevu.setDurum("Tamamlandı");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu) {
        randevu.setDurum("Gelmedi");
    }

    @Override
    public String getDurumAdi() {
        return "Planlandı";
    }
}