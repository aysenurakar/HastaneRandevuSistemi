package model;

public class Brans {
    private int bransId;
    private String bransAdi;

    public Brans() {
    }

    public Brans(int bransId, String bransAdi) {
        this.bransId = bransId;
        this.bransAdi = bransAdi;
    }

    public int getBransId() {
        return bransId;
    }

    public void setBransId(int bransId) {
        this.bransId = bransId;
    }

    public String getBransAdi() {
        return bransAdi;
    }

    public void setBransAdi(String bransAdi) {
        this.bransAdi = bransAdi;
    }

    @Override
    public String toString() {
        return bransAdi;
    }
}