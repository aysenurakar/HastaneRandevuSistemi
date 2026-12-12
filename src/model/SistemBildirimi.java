package model;

import java.time.format.DateTimeFormatter;

public class SistemBildirimi extends Bildirim {
    public SistemBildirimi(String mesaj) {
        super(mesaj);
    }

    @Override
    public void gonder() {
        String zaman = tarih.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        System.out.println("[Bildirim - " + zaman + "] " + mesaj);
    }
}