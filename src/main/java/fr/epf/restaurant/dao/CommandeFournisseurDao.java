package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.CommandeFournisseurStatut;
import fr.epf.restaurant.model.LigneCommandeFournisseur;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

@Repository
public class CommandeFournisseurDao {
    private final JdbcTemplate jdbcTemplate;
    public CommandeFournisseurDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CommandeFournisseur> getAll() {
        return jdbcTemplate.query("SELECT * FROM COMMANDE_FOURNISSEUR",
            new BeanPropertyRowMapper<>(CommandeFournisseur.class));
    }

    public List<CommandeFournisseur> getAll(String statut) {
        return jdbcTemplate.query("SELECT * FROM COMMANDE_FOURNISSEUR WHERE statut = ?",
            new BeanPropertyRowMapper<>(CommandeFournisseur.class), statut);
    }

    public CommandeFournisseur creer(CommandeFournisseur commande) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO COMMANDE_FOURNISSEUR (fournisseur_id, date_commande, statut) VALUES (?, ?, ?)",
                new String[]{"ID"});
            ps.setLong(1, commande.getFournisseurId());
            ps.setTimestamp(2, Timestamp.valueOf(commande.getDateCommande()));
            ps.setString(3, commande.getStatut().name());
            return ps;
        }, kh);
        commande.setId(kh.getKey().longValue());
        return commande;
    }

    public CommandeFournisseur envoyer(Long id) {
        jdbcTemplate.update("UPDATE COMMANDE_FOURNISSEUR SET statut = ? WHERE id = ?",
            CommandeFournisseurStatut.ENVOYEE.name(), id);
        return getById(id).orElseThrow();
    }

    public CommandeFournisseur recevoir(Long id) {
        jdbcTemplate.update("UPDATE COMMANDE_FOURNISSEUR SET statut = ? WHERE id = ?",
            CommandeFournisseurStatut.RECUE.name(), id);
        return getById(id).orElseThrow();
    }

    public CommandeFournisseur annuler(Long id) {
        jdbcTemplate.update("UPDATE COMMANDE_FOURNISSEUR SET statut = ? WHERE id = ?",
            CommandeFournisseurStatut.ANNULEE.name(), id);
        return getById(id).orElseThrow();
    }

    public void supprimer(Long id) {
        jdbcTemplate.update("DELETE FROM LIGNE_COMMANDE_FOURNISSEUR WHERE commande_fournisseur_id = ?", id);
        jdbcTemplate.update("DELETE FROM COMMANDE_FOURNISSEUR WHERE id = ?", id);
    }

    public Optional<CommandeFournisseur> getById(Long id) {
        return jdbcTemplate.query("SELECT * FROM COMMANDE_FOURNISSEUR WHERE id = ?",
            new BeanPropertyRowMapper<>(CommandeFournisseur.class), id).stream().findFirst();
    }

    public void saveLigne(Long commandeId, Long ingredientId, double quantiteCommandee,
                          java.math.BigDecimal prixUnitaire) {
        jdbcTemplate.update(
            "INSERT INTO LIGNE_COMMANDE_FOURNISSEUR " +
            "(commande_fournisseur_id, ingredient_id, quantite_commandee, prix_unitaire) VALUES (?, ?, ?, ?)",
            commandeId, ingredientId, quantiteCommandee, prixUnitaire
        );
    }

    public List<LigneCommandeFournisseur> findLignesByCommandeId(Long commandeId) {
        return jdbcTemplate.query(
            "SELECT * FROM LIGNE_COMMANDE_FOURNISSEUR WHERE commande_fournisseur_id = ? ORDER BY id",
            new BeanPropertyRowMapper<>(LigneCommandeFournisseur.class),
            commandeId
        );
    }
}