package sk.inferencia.dto;

import java.util.List;

public class PrehladDto {
    private final int pocetZamestnancov;
    private final int pocetOddeleni;
    private final List<String> dostupneOperacie;
    public PrehladDto(int pocetZamestnancov, int pocetOddeleni, List<String> dostupneOperacie) {
        this.pocetZamestnancov = pocetZamestnancov;
        this.pocetOddeleni = pocetOddeleni;
        this.dostupneOperacie = dostupneOperacie;
    }
    public int getPocetZamestnancov() {
        return pocetZamestnancov;
    }
    public int getPocetOddeleni() {
        return pocetOddeleni;
    }
    public List<String> getDostupneOperacie() {
        return dostupneOperacie;
    }
}