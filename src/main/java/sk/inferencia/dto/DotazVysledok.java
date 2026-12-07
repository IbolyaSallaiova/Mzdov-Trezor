package sk.inferencia.dto;

import java.util.List;

public class DotazVysledok {
    private final String operacia;
    private final String sql;
    private final List<Object> parametre;
    private final boolean povoleny;
    private final String chyba;
    private final Integer pocetZaznamov;
    private final Double vysledok;
    private DotazVysledok(String operacia, String sql, List<Object> parametre, boolean povoleny,
                           String chyba, Integer pocetZaznamov, Double vysledok) {
        this.operacia = operacia;
        this.sql = sql;
        this.parametre = parametre;
        this.povoleny = povoleny;
        this.chyba = chyba;
        this.pocetZaznamov = pocetZaznamov;
        this.vysledok = vysledok;
    }
    public static DotazVysledok uspesny(String operacia, String sql, List<Object> parametre,
                                         int pocetZaznamov, double vysledok) {
        return new DotazVysledok(operacia, sql, parametre, true, null, pocetZaznamov, vysledok);
    }
    public static DotazVysledok zamietnuty(String operacia, String sql, List<Object> parametre, String chyba) {
        return new DotazVysledok(operacia, sql, parametre, false, chyba, null, null);
    }
    public String getOperacia() {
        return operacia;
    }
    public String getSql() {
        return sql;
    }
    public List<Object> getParametre() {
        return parametre;
    }
    public boolean isPovoleny() {
        return povoleny;
    }
    public String getChyba() {
        return chyba;
    }
    public Integer getPocetZaznamov() {
        return pocetZaznamov;
    }
    public Double getVysledok() {
        return vysledok;
    }
}