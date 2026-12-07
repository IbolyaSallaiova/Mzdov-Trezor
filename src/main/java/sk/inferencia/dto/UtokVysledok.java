package sk.inferencia.dto;

public class UtokVysledok {
    private final int zamestnanecId;
    private final String zamestnanecMeno;
    private final String oddelenie;
    private final DotazVysledok prvyDotaz;
    private final DotazVysledok druhyDotaz;
    private final String vypocet;
    private final Double odvodenyPlat;
    private final String stav;
    public UtokVysledok(int zamestnanecId, String zamestnanecMeno, String oddelenie,
                         DotazVysledok prvyDotaz, DotazVysledok druhyDotaz,
                         String vypocet, Double odvodenyPlat, String stav) {
        this.zamestnanecId = zamestnanecId;
        this.zamestnanecMeno = zamestnanecMeno;
        this.oddelenie = oddelenie;
        this.prvyDotaz = prvyDotaz;
        this.druhyDotaz = druhyDotaz;
        this.vypocet = vypocet;
        this.odvodenyPlat = odvodenyPlat;
        this.stav = stav;
    }
    public int getZamestnanecId() {
        return zamestnanecId;
    }
    public String getZamestnanecMeno() {
        return zamestnanecMeno;
    }
    public String getOddelenie() {
        return oddelenie;
    }
    public DotazVysledok getPrvyDotaz() {
        return prvyDotaz;
    }
    public DotazVysledok getDruhyDotaz() {
        return druhyDotaz;
    }
    public String getVypocet() {
        return vypocet;
    }
    public Double getOdvodenyPlat() {
        return odvodenyPlat;
    }
    public String getStav() {
        return stav;
    }
}