package fr.epf.restaurant.controller;

import fr.epf.restaurant.dao.ClientDao;
import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.model.Client;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.LigneCommandeClient;
import fr.epf.restaurant.model.Plat;
import fr.epf.restaurant.service.CommandeClientService;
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
@RequestMapping("/api/commandes/client")
public class CommandeClientController {

    private final CommandeClientService commandeClientService;
    private final CommandeClientDao commandeClientDao;
    private final ClientDao clientDao;
    private final PlatDao platDao;

    public CommandeClientController(CommandeClientService commandeClientService,
                                    CommandeClientDao commandeClientDao,
                                    ClientDao clientDao,
                                    PlatDao platDao) {
        this.commandeClientService = commandeClientService;
        this.commandeClientDao = commandeClientDao;
        this.clientDao = clientDao;
        this.platDao = platDao;
    }

    @GetMapping
    public List<Map<String, Object>> getAll(@RequestParam(required = false) String statut) {
        return commandeClientService.getAll(statut).stream()
            .map(this::toResponse)
            .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return toResponse(commandeClientService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody CreerCommandeClientRequest request) {
        CommandeClient created = commandeClientService.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}/preparer")
    public PreparationResultDto preparer(@PathVariable Long id) {
        return commandeClientService.preparer(id);
    }

    @PutMapping("/{id}/servir")
    public Map<String, Object> servir(@PathVariable Long id) {
        return toResponse(commandeClientService.servir(id));
    }

    @PutMapping("/{id}/annuler")
    public Map<String, Object> annuler(@PathVariable Long id) {
        return toResponse(commandeClientService.annuler(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandeClientService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toResponse(CommandeClient commande) {
        Client client = clientDao.getById(commande.getClientId())
            .orElseThrow(() -> new NotFoundException("Client introuvable : " + commande.getClientId()));

        List<Map<String, Object>> lignes = commandeClientDao.findLignesByCommandeId(commande.getId()).stream()
            .map(this::toLigneResponse)
            .toList();

        Map<String, Object> mapped = new HashMap<>();
        mapped.put("id", commande.getId());
        mapped.put("client", client);
        mapped.put("dateCommande", commande.getDateCommande());
        mapped.put("statut", commande.getStatut());
        mapped.put("lignes", lignes);
        return mapped;
    }

    private Map<String, Object> toLigneResponse(LigneCommandeClient ligne) {
        Plat plat = platDao.getById(ligne.getPlatId())
            .orElseThrow(() -> new NotFoundException("Plat introuvable : " + ligne.getPlatId()));

        Map<String, Object> mapped = new HashMap<>();
        mapped.put("id", ligne.getId());
        mapped.put("commandeClientId", ligne.getCommandeClientId());
        mapped.put("plat", plat);
        mapped.put("quantite", ligne.getQuantite());
        return mapped;
    }
}
