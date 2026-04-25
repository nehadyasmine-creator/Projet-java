package fr.epf.restaurant.controller;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.Plat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plats")
public class PlatController {

    private final PlatDao platDao;
    private final IngredientDao ingredientDao;

    public PlatController(PlatDao platDao, IngredientDao ingredientDao) {
        this.platDao = platDao;
        this.ingredientDao = ingredientDao;
    }

    @GetMapping
    public List<Plat> getAll() {
        return platDao.getAll();
    }

    @PostMapping
    public ResponseEntity<Plat> create(@RequestBody Plat plat) {
        return ResponseEntity.status(HttpStatus.CREATED).body(platDao.creer(plat));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Plat plat = platDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Plat introuvable : " + id));

        List<Map<String, Object>> ingredients = platDao.findIngredientsByPlatId(id).stream()
            .map(row -> {
                Long ingredientId = ((Number) row.get("ingredientId")).longValue();
                Ingredient ingredient = ingredientDao.getById(ingredientId)
                    .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + ingredientId));

                Map<String, Object> mapped = new HashMap<>();
                mapped.put("ingredient", ingredient);
                mapped.put("quantiteRequise", row.get("quantiteRequise"));
                return mapped;
            })
            .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("id", plat.getId());
        response.put("nom", plat.getNom());
        response.put("description", plat.getDescription());
        response.put("prix", plat.getPrix());
        response.put("ingredients", ingredients);
        return response;
    }
}
