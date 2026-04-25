package fr.epf.restaurant.controller;

import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.model.Fournisseur;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fournisseurs")
public class FournisseurController {

    private final FournisseurDao fournisseurDao;

    public FournisseurController(FournisseurDao fournisseurDao) {
        this.fournisseurDao = fournisseurDao;
    }

    @GetMapping
    public List<Fournisseur> getAll() {
        return fournisseurDao.getAll();
    }

    @PostMapping
    public ResponseEntity<Fournisseur> create(@RequestBody Fournisseur fournisseur) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fournisseurDao.creer(fournisseur));
    }

    @GetMapping("/{id}/catalogue")
    public List<Map<String, Object>> getCatalogue(@PathVariable Long id) {
        fournisseurDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Fournisseur introuvable : " + id));
        return fournisseurDao.getCatalogue(id);
    }
}
