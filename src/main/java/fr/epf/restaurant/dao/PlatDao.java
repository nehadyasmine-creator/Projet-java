package fr.epf.restaurant.dao;
import fr.epf.restaurant.model.Plat;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.sql.PreparedStatement;

@Repository
public class PlatDao {

    private final JdbcTemplate jdbcTemplate;

    public PlatDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Plat> getAll() {
        return jdbcTemplate.query("SELECT * FROM PLAT", new BeanPropertyRowMapper<>(Plat.class));
    }

    public Optional<Plat> getById(Long id) {
        return jdbcTemplate.query("SELECT * FROM PLAT WHERE id = ?", new BeanPropertyRowMapper<>(Plat.class), id)
            .stream()
            .findFirst();
    }

    public Plat creer(Plat plat) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO PLAT (nom, description, prix) VALUES (?, ?, ?)",
                new String[]{"ID"}
            );
            ps.setString(1, plat.getNom());
            ps.setString(2, plat.getDescription());
            ps.setBigDecimal(3, plat.getPrix() == null ? BigDecimal.ZERO : plat.getPrix());
            return ps;
        }, kh);

        plat.setId(kh.getKey().longValue());
        return plat;
    }

    public List<Map<String, Object>> findIngredientsByPlatId(Long platId) {
        return jdbcTemplate.query(
            "SELECT i.id, i.nom, i.stock_actuel, pi.quantite_requise " +
            "FROM INGREDIENT i " +
            "JOIN PLAT_INGREDIENT pi ON i.id = pi.ingredient_id " +
            "WHERE pi.plat_id = ?",
            (rs, rowNum) -> {
                Map<String, Object> row = new HashMap<>();
                row.put("ingredientId", rs.getLong("id"));
                row.put("nom", rs.getString("nom"));
                row.put("stockActuel", rs.getDouble("stock_actuel"));
                row.put("quantiteRequise", rs.getDouble("quantite_requise"));
                return row;
            },
            platId
        );
    }
}