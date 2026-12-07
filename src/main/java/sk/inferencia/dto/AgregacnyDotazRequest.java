package sk.inferencia.dto;

public class AgregacnyDotazRequest {
    private String operacia;
    private String oddelenie;
    private Integer minVek;
    private Integer maxVek;
    private Integer vylucenyId;
    public AgregacnyDotazRequest() {
    }

    public String getOperacia() {
        return operacia;
    }
    public void setOperacia(String operacia) {
        this.operacia = operacia;
    }
    public String getOddelenie() {
        return oddelenie;
    }
    public void setOddelenie(String oddelenie) {
        this.oddelenie = oddelenie;
    }
    public Integer getMinVek() {
        return minVek;
    }
    public void setMinVek(Integer minVek) {
        this.minVek = minVek;
    }
    public Integer getMaxVek() {
        return maxVek;
    }
    public void setMaxVek(Integer maxVek) {
        this.maxVek = maxVek;
    }
    public Integer getVylucenyId() {
        return vylucenyId;
    }
    public void setVylucenyId(Integer vylucenyId) {
        this.vylucenyId = vylucenyId;
    }
}