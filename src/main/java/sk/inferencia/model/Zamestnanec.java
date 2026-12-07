package sk.inferencia.model;

public class Zamestnanec {
    private final int id;
    private final String meno;
    private final String oddelenie;
    private final int vek;
    private final int plat;
    public Zamestnanec(int id, String meno, String oddelenie, int vek, int plat) {
        this.id = id;
        this.meno = meno;
        this.oddelenie = oddelenie;
        this.vek = vek;
        this.plat = plat;
    }
    public int getId() {
        return id;
    }
    public String getMeno() {
        return meno;
    }
    public String getOddelenie() {
        return oddelenie;
    }
    public int getVek() {
        return vek;
    }
    public int getPlat() {
        return plat;
    }
}