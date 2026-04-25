package fr.epf.restaurant.dao;
import fr.epf.restaurant.model.Client;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.sql.PreparedStatement;

@Repository
public class ClientDao {

    private final JdbcTemplate jdbcTemplate;

    public ClientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Client> getAll() {
        return jdbcTemplate.query("SELECT * FROM CLIENT", new BeanPropertyRowMapper<>(Client.class));
    }

    public Optional<Client> getById(Long clientId) {
        return jdbcTemplate.query("SELECT * FROM CLIENT WHERE id = ?",
            new BeanPropertyRowMapper<>(Client.class), clientId)
            .stream()
            .findFirst();
    }

    public Client creer(Client client) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO CLIENT (nom, prenom, email, telephone) VALUES (?, ?, ?, ?)",
                new String[]{"ID"}
            );
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            return ps;
        }, kh);

        client.setId(kh.getKey().longValue());
        return client;
    }
}