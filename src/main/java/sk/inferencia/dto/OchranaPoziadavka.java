package sk.inferencia.dto;

public class OchranaPoziadavka {
    private boolean minimalnaVelkostSkupiny;
    private boolean obmedzeniePodobnychDotazov;
    public OchranaPoziadavka() {
    }
    public boolean isMinimalnaVelkostSkupiny() {
        return minimalnaVelkostSkupiny;
    }
    public void setMinimalnaVelkostSkupiny(boolean minimalnaVelkostSkupiny) {
        this.minimalnaVelkostSkupiny = minimalnaVelkostSkupiny;
    }
    public boolean isObmedzeniePodobnychDotazov() {
        return obmedzeniePodobnychDotazov;
    }
    public void setObmedzeniePodobnychDotazov(boolean obmedzeniePodobnychDotazov) {
        this.obmedzeniePodobnychDotazov = obmedzeniePodobnychDotazov;
    }
}