package sk.inferencia.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import sk.inferencia.dto.ZamestnanecDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ZamestnanecRepository {
    private static final String TABULKA = "zamestnanci";
    private final JdbcTemplate jdbcTemplate;
    public ZamestnanecRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public List<ZamestnanecDto> najdiVerejneVsetky() {
        String sql = "SELECT id, meno, oddelenie, vek FROM " + TABULKA + " ORDER BY id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new ZamestnanecDto(
                rs.getInt("id"), rs.getString("meno"), rs.getString("oddelenie"), rs.getInt("vek")));
    }
    public Optional<ZamestnanecDto> najdiVerejnePodlaId(int id) {
        String sql = "SELECT id, meno, oddelenie, vek FROM " + TABULKA + " WHERE id = ?";
        List<ZamestnanecDto> vysledky = jdbcTemplate.query(sql, (rs, rowNum) -> new ZamestnanecDto(
                rs.getInt("id"), rs.getString("meno"), rs.getString("oddelenie"), rs.getInt("vek")), id);
        return vysledky.isEmpty() ? Optional.empty() : Optional.of(vysledky.get(0));
    }
    public int pocetVsetkych() {
        Integer pocet = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + TABULKA, Integer.class);
        return pocet == null ? 0 : pocet;
    }
    public int pocetOddeleni() {
        Integer pocet = jdbcTemplate.queryForObject("SELECT COUNT(DISTINCT oddelenie) FROM " + TABULKA, Integer.class);
        return pocet == null ? 0 : pocet;
    }
    public List<Integer> najdiZhodneId(ZamestnanecFilter filter) {
        ZostavenyDotaz dotaz = zostavDotaz("id", filter);
        return jdbcTemplate.queryForList(dotaz.sql(), Integer.class, dotaz.parametre().toArray());
    }
    public ZostavenyDotazSVysledkom vykonajAgregaciu(String selectVyraz, ZamestnanecFilter filter) {
        ZostavenyDotaz dotaz = zostavDotaz(selectVyraz, filter);
        Double vysledok = jdbcTemplate.queryForObject(dotaz.sql(), Double.class, dotaz.parametre().toArray());
        return new ZostavenyDotazSVysledkom(dotaz.sql(), dotaz.parametre(), vysledok);
    }
    private ZostavenyDotaz zostavDotaz(String selectVyraz, ZamestnanecFilter filter) {
        StringBuilder sql = new StringBuilder("SELECT " + selectVyraz + " FROM " + TABULKA);
        List<Object> parametre = new ArrayList<>();
        List<String> podmienky = new ArrayList<>();
        if (filter.getOddelenie() != null) {
            podmienky.add("oddelenie = ?");
            parametre.add(filter.getOddelenie());
        }
        if (filter.getMinVek() != null) {
            podmienky.add("vek >= ?");
            parametre.add(filter.getMinVek());
        }
        if (filter.getMaxVek() != null) {
            podmienky.add("vek <= ?");
            parametre.add(filter.getMaxVek());
        }
        if (filter.getVylucenyId() != null) {
            podmienky.add("id != ?");
            parametre.add(filter.getVylucenyId());
        }
        if (!podmienky.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", podmienky));
        }
        sql.append(";");
        return new ZostavenyDotaz(sql.toString(), parametre);
    }

    public record ZostavenyDotazSVysledkom(String sql, List<Object> parametre, Double vysledok) {
    }
}