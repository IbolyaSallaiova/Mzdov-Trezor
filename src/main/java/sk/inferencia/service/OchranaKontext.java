package sk.inferencia.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class OchranaKontext {
    private boolean minimalnaVelkostSkupiny = false;
    private boolean obmedzeniePodobnychDotazov = false;
    private final List<Set<Integer>> historia = new ArrayList<>();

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

    public List<Set<Integer>> getHistoria() {
        return historia;
    }
}