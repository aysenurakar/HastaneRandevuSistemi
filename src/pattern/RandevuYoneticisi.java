package pattern;

import model.Randevu;
import model.SistemBildirimi;

import java.util.ArrayList;
import java.util.List;

public class RandevuYoneticisi {
    private static RandevuYoneticisi instance;
    private final List<RandevuObserver> gozlemciler = new ArrayList<>();

    private RandevuYoneticisi() {
    }

    public static synchronized RandevuYoneticisi getInstance() {
        if (instance == null) {
            instance = new RandevuYoneticisi();
        }
        return instance;
    }

    public void ekle(RandevuObserver observer) {
        if (observer != null && !gozlemciler.contains(observer)) {
            gozlemciler.add(observer);
        }
    }

    public void cikar(RandevuObserver observer) {
        gozlemciler.remove(observer);
    }

    public void bildir(Randevu randevu) {
        if (randevu == null) {
            return;
        }
        SistemBildirimi bildirim = new SistemBildirimi(
                "Randevu guncellendi (#" + randevu.getRandevuId() + ") - Durum: " + randevu.getDurum()
        );
        bildirim.gonder();

        for (RandevuObserver gozlemci : new ArrayList<>(gozlemciler)) {
            gozlemci.guncelle(randevu);
        }
    }
}