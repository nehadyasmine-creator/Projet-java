package fr.epf.restaurant;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.dto.LigneCommandeClientDto;
import fr.epf.restaurant.dto.LigneCommandeFournisseurDto;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.exception.StatutInvalideException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.service.CommandeClientService;
import fr.epf.restaurant.service.CommandeFournisseurService;
import fr.epf.restaurant.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(classes = TestConfig.class)
public class ServiceTest {

    @Autowired
    private CommandeClientService commandeClientService;

    @Autowired
    private CommandeFournisseurService commandeFournisseurService;

    @Autowired
    private StockService stockService;

    @Autowired
    private IngredientDao ingredientDao;

    @Test
    void clientInexistantLeverNotFoundException() {
        CreerCommandeClientRequest request = new CreerCommandeClientRequest(
            999L,
            List.of(new LigneCommandeClientDto(1L, 2))
        );
        assertThrows(NotFoundException.class, () -> {
            commandeClientService.creer(request);
        });
    }

    @Test
    void platInexistantLeverNotFoundException() {
        CreerCommandeClientRequest request = new CreerCommandeClientRequest(
            1L,
            List.of(new LigneCommandeClientDto(999L, 2))
        );
        assertThrows(NotFoundException.class, () -> {
            commandeClientService.creer(request);
        });
    }

    @Test
    void stockInsuffisantLeverException() {
        ingredientDao.updateStock(1L, 0.0);
        CreerCommandeClientRequest request = new CreerCommandeClientRequest(
            1L,
            List.of(new LigneCommandeClientDto(1L, 1))
        );
        CommandeClient commande = commandeClientService.creer(request);
        assertThrows(StockInsuffisantException.class, () -> {
            commandeClientService.preparer(commande.getId());
        });
    }

    @Test
    void servirEnAttenteLeverStatutInvalide() {
        CreerCommandeClientRequest request = new CreerCommandeClientRequest(
            1L,
            List.of(new LigneCommandeClientDto(2L, 1))
        );
        CommandeClient commande = commandeClientService.creer(request);
        assertThrows(StatutInvalideException.class, () -> {
            commandeClientService.servir(commande.getId());
        });
    }

    @Test
    void ingredientSousSeuilRetourne() {
        ingredientDao.updateStock(1L, 0.0);
        List<Ingredient> alertes = stockService.getAlertes();
        assertTrue(alertes.stream().anyMatch(i -> i.getId().equals(1L)));
    }

    @Test
    void ingredientAuSeuilNonRetourne() {
        ingredientDao.updateStock(1L, 200.0);
        List<Ingredient> alertes = stockService.getAlertes();
        assertFalse(alertes.stream().anyMatch(i -> i.getId().equals(1L)));
    }

    @Test
    void fournisseurInexistantLeverNotFoundException() {
        CreerCommandeFournisseurRequest request = new CreerCommandeFournisseurRequest(
            999L,
            List.of(new LigneCommandeFournisseurDto(1L, 100.0, BigDecimal.valueOf(0.05)))
        );
        assertThrows(NotFoundException.class, () -> {
            commandeFournisseurService.creer(request);
        });
    }

    @Test
    void receptionCommandeMajStock() {
        Ingredient avant = ingredientDao.getById(1L).orElseThrow();
        double stockAvant = avant.getStockActuel();
        CreerCommandeFournisseurRequest request = new CreerCommandeFournisseurRequest(
            1L,
            List.of(new LigneCommandeFournisseurDto(1L, 100.0, BigDecimal.valueOf(0.05)))
        );
        CommandeFournisseur commande = commandeFournisseurService.creer(request);
        commandeFournisseurService.envoyer(commande.getId());
        commandeFournisseurService.recevoir(commande.getId());
        Ingredient apres = ingredientDao.getById(1L).orElseThrow();
        assertEquals(stockAvant + 100.0, apres.getStockActuel(), 0.001);
    }
}