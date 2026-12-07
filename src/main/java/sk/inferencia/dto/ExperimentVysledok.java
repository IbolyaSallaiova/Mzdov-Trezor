package sk.inferencia.dto;

public class ExperimentVysledok {
    private final String nazov;
    private final boolean minimalnaVelkostSkupiny;
    private final boolean obmedzeniePodobnychDotazov;
    private final DotazVysledok prvyDotaz;
    private final DotazVysledok druhyDotaz;
    private final Double odvodenyPlat;
    private final String stav;
    public ExperimentVysledok(String nazov, boolean minimalnaVelkostSkupiny, boolean obmedzeniePodobnychDotazov,
                               DotazVysledok prvyDotaz, DotazVysledok druhyDotaz, Double odvodenyPlat,
                               String stav) {
        this.nazov = nazov;
        this.minimalnaVelkostSkupiny = minimalnaVelkostSkupiny;
        this.obmedzeniePodobnychDotazov = obmedzeniePodobnychDotazov;
        this.prvyDotaz = prvyDotaz;
        this.druhyDotaz = druhyDotaz;
        this.odvodenyPlat = odvodenyPlat;
        this.stav = stav;
    }
    public String getNazov() {
        return nazov;
    }
    public boolean isMinimalnaVelkostSkupiny() {
        return minimalnaVelkostSkupiny;
    }
    public boolean isObmedzeniePodobnychDotazov() {
        return obmedzeniePodobnychDotazov;
    }
    public DotazVysledok getPrvyDotaz() {
        return prvyDotaz;
    }
    public DotazVysledok getDruhyDotaz() {
        return druhyDotaz;
    }
    public Double getOdvodenyPlat() {
        return odvodenyPlat;
    }
    public String getStav() {
        return stav;
    }
}