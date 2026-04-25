package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.LigneCommandeClient;
import fr.epf.restaurant.model.LigneCommandeFournisseur;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StockService {

    private final IngredientDao ingredientDao;
    private final PlatDao platDao;

    public StockService(IngredientDao ingredientDao, PlatDao platDao) {
        this.ingredientDao = ingredientDao;
        this.platDao = platDao;
    }

    public void consommer(List<LigneCommandeClient> lignes) {
        Map<Long, Double> quantitesParIngredient = new HashMap<>();

        for (LigneCommandeClient ligne : lignes) {
            List<Map<String, Object>> ingredients = platDao.findIngredientsByPlatId(ligne.getPlatId());
            for (Map<String, Object> row : ingredients) {
                Long ingredientId = ((Number) row.get("ingredientId")).longValue();
                double quantiteRequise = ((Number) row.get("quantiteRequise")).doubleValue();
                double quantiteNecessaire = quantiteRequise * ligne.getQuantite();

                quantitesParIngredient.merge(ingredientId, quantiteNecessaire, Double::sum);
            }
        }

        for (Map.Entry<Long, Double> entry : quantitesParIngredient.entrySet()) {
            Long ingredientId = entry.getKey();
            double quantiteNecessaire = entry.getValue();

            Ingredient ingredient = ingredientDao.getById(ingredientId)
                .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + ingredientId));

            if (ingredient.getStockActuel() < quantiteNecessaire) {
                throw new StockInsuffisantException(
                    "Stock insuffisant pour l'ingrédient : " + ingredient.getNom() +
                    " (disponible: " + ingredient.getStockActuel() +
                    ", nécessaire: " + quantiteNecessaire + ")"
                );
            }
        }

        for (Map.Entry<Long, Double> entry : quantitesParIngredient.entrySet()) {
            Long ingredientId = entry.getKey();
            double quantiteNecessaire = entry.getValue();

            Ingredient ingredient = ingredientDao.getById(ingredientId)
                .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + ingredientId));
            ingredientDao.updateStock(ingredientId, ingredient.getStockActuel() - quantiteNecessaire);
        }
    }

    public void reapprovisionner(List<LigneCommandeFournisseur> lignes) {
        for (LigneCommandeFournisseur ligne : lignes) {
            Ingredient ingredient = ingredientDao.getById(ligne.getIngredientId())
                .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + ligne.getIngredientId()));
            ingredientDao.updateStock(ligne.getIngredientId(),
                ingredient.getStockActuel() + ligne.getQuantiteCommandee());
        }
    }

    public List<Ingredient> getAlertes() {
        return ingredientDao.getAlertes();
    }
}
