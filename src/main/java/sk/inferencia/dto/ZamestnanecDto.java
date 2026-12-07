package sk.inferencia.dto;

public class ZamestnanecDto {
    private final int id;
    private final String meno;
    private final String oddelenie;
    private final int vek;
    public ZamestnanecDto(int id, String meno, String oddelenie, int vek) {
        this.id = id;
        this.meno = meno;
        this.oddelenie = oddelenie;
        this.vek = vek;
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
}