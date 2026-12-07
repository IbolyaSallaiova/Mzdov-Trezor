package sk.inferencia.dto;

public class OchranaStav {
    private final boolean minimalnaVelkostSkupiny;
    private final boolean obmedzeniePodobnychDotazov;
    private final int velkostHistorie;
    public OchranaStav(boolean minimalnaVelkostSkupiny, boolean obmedzeniePodobnychDotazov, int velkostHistorie) {
        this.minimalnaVelkostSkupiny = minimalnaVelkostSkupiny;
        this.obmedzeniePodobnychDotazov = obmedzeniePodobnychDotazov;
        this.velkostHistorie = velkostHistorie;
    }
    public boolean isMinimalnaVelkostSkupiny() {
        return minimalnaVelkostSkupiny;
    }
    public boolean isObmedzeniePodobnychDotazov() {
        return obmedzeniePodobnychDotazov;
    }
    public int getVelkostHistorie() {
        return velkostHistorie;
    }
}