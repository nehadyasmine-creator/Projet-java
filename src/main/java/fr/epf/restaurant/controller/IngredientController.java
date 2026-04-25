package fr.epf.restaurant.controller;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.RecommandationDto;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.model.Ingredient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientDao ingredientDao;

    public IngredientController(IngredientDao ingredientDao) {
        this.ingredientDao = ingredientDao;
    }

    @GetMapping
    public List<Ingredient> getAll() {
        return ingredientDao.getAll();
    }

    @GetMapping("/alertes")
    public List<Ingredient> getAlertes() {
        return ingredientDao.getAlertes();
    }

    @GetMapping("/{id}/recommandation")
    public RecommandationDto getRecommandation(@PathVariable Long id) {
        ingredientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + id));

        return ingredientDao.getRecommandation(id)
            .orElseThrow(() -> new NotFoundException("Aucune recommandation disponible pour l'ingrédient : " + id));
    }

    @GetMapping("/{id}/prix")
    public List<Map<String, Object>> getPrix(@PathVariable Long id) {
        ingredientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + id));
        return ingredientDao.getPrix(id);
    }
}
