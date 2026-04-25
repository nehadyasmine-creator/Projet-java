package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.CommandeClientStatut;
import fr.epf.restaurant.model.LigneCommandeClient;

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
public class CommandeClientDao {
    private final JdbcTemplate jdbcTemplate;

    public CommandeClientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CommandeClient> getAll() {
        return jdbcTemplate.query("SELECT * FROM COMMANDE_CLIENT",
            new BeanPropertyRowMapper<>(CommandeClient.class));
    }

    public List<CommandeClient> getAll(String statut) {
        return jdbcTemplate.query("SELECT * FROM COMMANDE_CLIENT WHERE statut = ?",
            new BeanPropertyRowMapper<>(CommandeClient.class), statut);
    }

    public CommandeClient creer(CommandeClient commande) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO COMMANDE_CLIENT (client_id, date_commande, statut) VALUES (?, ?, ?)",
                new String[]{"ID"});
            ps.setLong(1, commande.getClientId());
            ps.setTimestamp(2, Timestamp.valueOf(commande.getDateCommande()));
            ps.setString(3, commande.getStatut().name());
            return ps;
        }, kh);
        commande.setId(kh.getKey().longValue());
        return commande;
    }

    public CommandeClient preparer(Long id) {
        jdbcTemplate.update("UPDATE COMMANDE_CLIENT SET statut = ? WHERE id = ?",
            CommandeClientStatut.EN_PREPARATION.name(), id);
        return getById(id).orElseThrow();
    }

    public CommandeClient servir(Long id) {
        jdbcTemplate.update("UPDATE COMMANDE_CLIENT SET statut = ? WHERE id = ?",
            CommandeClientStatut.SERVIE.name(), id);
        return getById(id).orElseThrow();
    }

    public CommandeClient annuler(Long id) {
        jdbcTemplate.update("UPDATE COMMANDE_CLIENT SET statut = ? WHERE id = ?",
            CommandeClientStatut.ANNULEE.name(), id);
        return getById(id).orElseThrow();
    }

    public void supprimer(Long id) {
        jdbcTemplate.update("DELETE FROM LIGNE_COMMANDE_CLIENT WHERE commande_client_id = ?", id);
        jdbcTemplate.update("DELETE FROM COMMANDE_CLIENT WHERE id = ?", id);
    }

    public Optional<CommandeClient> getById(Long id) {
        return jdbcTemplate.query("SELECT * FROM COMMANDE_CLIENT WHERE id = ?",
            new BeanPropertyRowMapper<>(CommandeClient.class), id).stream().findFirst();
    }

    public void saveLigne(Long id, Long platId, int quantite) {
        jdbcTemplate.update("INSERT INTO LIGNE_COMMANDE_CLIENT" +
        "(commande_client_id, plat_id, quantite) VALUES (?, ?, ?)", id, platId, quantite);
    }

    public List<LigneCommandeClient> findLignesByCommandeId(Long commandeId) {
        return jdbcTemplate.query(
            "SELECT * FROM LIGNE_COMMANDE_CLIENT WHERE commande_client_id = ? ORDER BY id",
            new BeanPropertyRowMapper<>(LigneCommandeClient.class),
            commandeId
        );
    }
}