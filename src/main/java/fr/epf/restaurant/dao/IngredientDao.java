package fr.epf.restaurant.dao;

import fr.epf.restaurant.dto.RecommandationDto;
import fr.epf.restaurant.model.Ingredient;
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
import java.sql.Statement;

@Repository
public class IngredientDao {

    private final JdbcTemplate jdbcTemplate;

    public IngredientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Ingredient> getAll() {
        return jdbcTemplate.query("SELECT * FROM INGREDIENT", new BeanPropertyRowMapper<>(Ingredient.class));
    }

    public List<Ingredient> getAlertes() {
        return jdbcTemplate.query("SELECT * FROM INGREDIENT WHERE stock_actuel < seuil_alerte",
            new BeanPropertyRowMapper<>(Ingredient.class));
    }

    public Optional<Ingredient> getById(Long ingredientId) {
        return jdbcTemplate.query("SELECT * FROM INGREDIENT WHERE id = ?",
            new BeanPropertyRowMapper<>(Ingredient.class), ingredientId)
            .stream()
            .findFirst();
    }

    public Ingredient creer(Ingredient ingredient) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO INGREDIENT (nom, unite, stock_actuel, seuil_alerte) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, ingredient.getNom());
            ps.setString(2, ingredient.getUnite());
            ps.setDouble(3, ingredient.getStockActuel());
            ps.setDouble(4, ingredient.getSeuilAlerte());
            return ps;
        }, kh);

        ingredient.setId(kh.getKey().longValue());
        return ingredient;
    }

    public Optional<RecommandationDto> getRecommandation(Long id) {
        Optional<Ingredient> ingredientOpt = getById(id);
        if (ingredientOpt.isEmpty()) {
            return Optional.empty();
        }

        Ingredient ingredient = ingredientOpt.get();

        List<RecommandationDto> results = jdbcTemplate.query(
            "SELECT f.id as fournisseur_id, f.nom as fournisseur_nom, fi.prix_unitaire as prix_unitaire " +
            "FROM FOURNISSEUR f " +
            "JOIN FOURNISSEUR_INGREDIENT fi ON f.id = fi.fournisseur_id " +
            "WHERE fi.ingredient_id = ? " +
            "ORDER BY fi.prix_unitaire ASC " +
            "LIMIT 1",
            (rs, rowNum) -> {
                double stock = ingredient.getStockActuel();
                double seuil = ingredient.getSeuilAlerte();
                double quantite = stock < seuil ? 2 * (seuil - stock) : seuil;
                int quantiteRecommandee = (int) Math.ceil(quantite);

                return new RecommandationDto(
                    ingredient.getId(),
                    rs.getLong("fournisseur_id"),
                    rs.getString("fournisseur_nom"),
                    rs.getBigDecimal("prix_unitaire"),
                    quantiteRecommandee
                );
            },
            id
        );

        if (results.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(results.get(0));
    }

    public List<Map<String, Object>> getPrix(Long id) {
        return jdbcTemplate.query(
            "SELECT f.id as fournisseur_id, f.nom as fournisseur_nom, fi.prix_unitaire as prix_unitaire " +
            "FROM FOURNISSEUR f " +
            "JOIN FOURNISSEUR_INGREDIENT fi ON f.id = fi.fournisseur_id " +
            "WHERE fi.ingredient_id = ? " +
            "ORDER BY fi.prix_unitaire ASC",
            (rs, rowNum) -> {
                Map<String, Object> row = new HashMap<>();
                row.put("fournisseurId", rs.getLong("fournisseur_id"));
                row.put("fournisseurNom", rs.getString("fournisseur_nom"));
                row.put("prixUnitaire", rs.getBigDecimal("prix_unitaire"));
                return row;
            },
            id
        );
    }

    public void updateStock(Long ingredientId, double d) {
        jdbcTemplate.update("UPDATE INGREDIENT SET stock_actuel = ? WHERE id = ?", d, ingredientId);
    }
}