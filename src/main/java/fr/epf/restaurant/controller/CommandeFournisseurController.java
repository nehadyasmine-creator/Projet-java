package fr.epf.restaurant.controller;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.Fournisseur;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.LigneCommandeFournisseur;
import fr.epf.restaurant.service.CommandeFournisseurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commandes/fournisseur")
public class CommandeFournisseurController {

    private final CommandeFournisseurService commandeFournisseurService;
    private final CommandeFournisseurDao commandeFournisseurDao;
    private final FournisseurDao fournisseurDao;
    private final IngredientDao ingredientDao;

    public CommandeFournisseurController(CommandeFournisseurService commandeFournisseurService,
                                         CommandeFournisseurDao commandeFournisseurDao,
                                         FournisseurDao fournisseurDao,
                                         IngredientDao ingredientDao) {
        this.commandeFournisseurService = commandeFournisseurService;
        this.commandeFournisseurDao = commandeFournisseurDao;
        this.fournisseurDao = fournisseurDao;
        this.ingredientDao = ingredientDao;
    }

    @GetMapping
    public List<Map<String, Object>> getAll(@RequestParam(required = false) String statut) {
        return commandeFournisseurService.getAll(statut).stream()
            .map(this::toResponse)
            .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return toResponse(commandeFournisseurService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody CreerCommandeFournisseurRequest request) {
        CommandeFournisseur created = commandeFournisseurService.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}/envoyer")
    public Map<String, Object> envoyer(@PathVariable Long id) {
        return toResponse(commandeFournisseurService.envoyer(id));
    }

    @PutMapping("/{id}/recevoir")
    public Map<String, Object> recevoir(@PathVariable Long id) {
        return toResponse(commandeFournisseurService.recevoir(id));
    }

    @PutMapping("/{id}/annuler")
    public Map<String, Object> annuler(@PathVariable Long id) {
        return toResponse(commandeFournisseurService.annuler(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandeFournisseurService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toResponse(CommandeFournisseur commande) {
        Fournisseur fournisseur = fournisseurDao.getById(commande.getFournisseurId())
            .orElseThrow(() -> new NotFoundException("Fournisseur introuvable : " + commande.getFournisseurId()));

        List<Map<String, Object>> lignes = commandeFournisseurDao.findLignesByCommandeId(commande.getId()).stream()
            .map(this::toLigneResponse)
            .toList();

        Map<String, Object> mapped = new HashMap<>();
        mapped.put("id", commande.getId());
        mapped.put("fournisseur", fournisseur);
        mapped.put("dateCommande", commande.getDateCommande());
        mapped.put("statut", commande.getStatut());
        mapped.put("lignes", lignes);
        return mapped;
    }

    private Map<String, Object> toLigneResponse(LigneCommandeFournisseur ligne) {
        Ingredient ingredient = ingredientDao.getById(ligne.getIngredientId())
            .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + ligne.getIngredientId()));

        Map<String, Object> mapped = new HashMap<>();
        mapped.put("id", ligne.getId());
        mapped.put("commandeFournisseurId", ligne.getCommandeFournisseurId());
        mapped.put("ingredient", ingredient);
        mapped.put("quantiteCommandee", ligne.getQuantiteCommandee());
        mapped.put("prixUnitaire", ligne.getPrixUnitaire());
        return mapped;
    }
}
