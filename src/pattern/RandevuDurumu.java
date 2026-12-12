package pattern;

import model.Randevu;

public interface RandevuDurumu {
    void onayla(Randevu randevu);
    void iptalEt(Randevu randevu);
    void tamamla(Randevu randevu);
    void gelmediIsaretle(Randevu randevu);
    String getDurumAdi();
}