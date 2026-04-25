package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.Fournisseur;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.sql.PreparedStatement;

@Repository
public class FournisseurDao {

    private final JdbcTemplate jdbcTemplate;

    public FournisseurDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Fournisseur> getAll() {
        return jdbcTemplate.query("SELECT * FROM FOURNISSEUR", new BeanPropertyRowMapper<>(Fournisseur.class));
    }

    public Optional<Fournisseur> getById(Long id) {
        return jdbcTemplate.query("SELECT * FROM FOURNISSEUR WHERE id = ?",
            new BeanPropertyRowMapper<>(Fournisseur.class), id)
            .stream()
            .findFirst();
    }

    public Fournisseur creer(Fournisseur fournisseur) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO FOURNISSEUR (nom, contact, email) VALUES (?, ?, ?)",
                new String[]{"ID"}
            );
            ps.setString(1, fournisseur.getNom());
            ps.setString(2, fournisseur.getContact());
            ps.setString(3, fournisseur.getEmail());
            return ps;
        }, kh);

        fournisseur.setId(kh.getKey().longValue());
        return fournisseur;
    }

    public List<Map<String, Object>> getCatalogue(Long id) {
        return jdbcTemplate.query(
            "SELECT i.id as ingredient_id, i.nom as ingredient_nom, " +
            "i.unite as ingredient_unite, fi.prix_unitaire as prix_unitaire " +
            "FROM FOURNISSEUR_INGREDIENT fi " +
            "JOIN INGREDIENT i ON i.id = fi.ingredient_id " +
            "WHERE fi.fournisseur_id = ? " +
            "ORDER BY i.nom ASC",
            (rs, rowNum) -> {
                Map<String, Object> row = new HashMap<>();
                row.put("ingredientId", rs.getLong("ingredient_id"));
                row.put("ingredientNom", rs.getString("ingredient_nom"));
                row.put("ingredientUnite", rs.getString("ingredient_unite"));
                row.put("prixUnitaire", rs.getBigDecimal("prix_unitaire"));
                return row;
            },
            id
        );
    }
}

