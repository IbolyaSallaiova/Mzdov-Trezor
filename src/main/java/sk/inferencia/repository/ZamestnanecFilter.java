package sk.inferencia.repository;

public class ZamestnanecFilter {
    private final String oddelenie;
    private final Integer minVek;
    private final Integer maxVek;
    private final Integer vylucenyId;
    public ZamestnanecFilter(String oddelenie, Integer minVek, Integer maxVek, Integer vylucenyId) {
        this.oddelenie = oddelenie;
        this.minVek = minVek;
        this.maxVek = maxVek;
        this.vylucenyId = vylucenyId;
    }
    public String getOddelenie() {
        return oddelenie;
    }
    public Integer getMinVek() {
        return minVek;
    }
    public Integer getMaxVek() {
        return maxVek;
    }
    public Integer getVylucenyId() {
        return vylucenyId;
    }
}