package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.dto.LigneCommandeFournisseurDto;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.exception.StatutInvalideException;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.CommandeFournisseurStatut;
import fr.epf.restaurant.model.LigneCommandeFournisseur;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommandeFournisseurService {

    private final CommandeFournisseurDao commandeFournisseurDao;
    private final FournisseurDao fournisseurDao;
    private final IngredientDao ingredientDao;
    private final StockService stockService;

    public CommandeFournisseurService(CommandeFournisseurDao commandeFournisseurDao,
                                      FournisseurDao fournisseurDao, IngredientDao ingredientDao,
                                      StockService stockService) {
        this.commandeFournisseurDao = commandeFournisseurDao;
        this.fournisseurDao = fournisseurDao;
        this.ingredientDao = ingredientDao;
        this.stockService = stockService;
    }

    public List<CommandeFournisseur> getAll(String statut) {
        if (statut != null && !statut.isBlank()) {
            return commandeFournisseurDao.getAll(statut);
        }
        return commandeFournisseurDao.getAll();
    }

    public CommandeFournisseur getById(Long id) {
        return commandeFournisseurDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));
    }

    public CommandeFournisseur creer(CreerCommandeFournisseurRequest request) {
        fournisseurDao.getById(request.fournisseurId())
            .orElseThrow(() -> new NotFoundException("Fournisseur introuvable : " + request.fournisseurId()));

        for (LigneCommandeFournisseurDto ligne : request.lignes()) {
            ingredientDao.getById(ligne.ingredientId())
                .orElseThrow(() -> new NotFoundException("Ingrédient introuvable : " + ligne.ingredientId()));
        }

        CommandeFournisseur commande = new CommandeFournisseur();
        commande.setFournisseurId(request.fournisseurId());
        commande.setDateCommande(LocalDateTime.now());
        commande.setStatut(CommandeFournisseurStatut.EN_ATTENTE);
        CommandeFournisseur saved = commandeFournisseurDao.creer(commande);

        for (LigneCommandeFournisseurDto ligne : request.lignes()) {
            commandeFournisseurDao.saveLigne(saved.getId(), ligne.ingredientId(),
                ligne.quantite(), ligne.prixUnitaire());
        }

        return saved;
    }

    public CommandeFournisseur envoyer(Long id) {
        CommandeFournisseur commande = commandeFournisseurDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));

        if (commande.getStatut() != CommandeFournisseurStatut.EN_ATTENTE) {
            throw new StatutInvalideException(
                "La commande doit être EN_ATTENTE pour être envoyée, statut actuel : " + commande.getStatut()
            );
        }

        return commandeFournisseurDao.envoyer(id);
    }

    public CommandeFournisseur recevoir(Long id) {
        CommandeFournisseur commande = commandeFournisseurDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));

        if (commande.getStatut() != CommandeFournisseurStatut.ENVOYEE) {
            throw new StatutInvalideException(
                "La commande doit être ENVOYEE pour être reçue, statut actuel : " + commande.getStatut()
            );
        }

        List<LigneCommandeFournisseur> lignes = commandeFournisseurDao.findLignesByCommandeId(id);
        stockService.reapprovisionner(lignes);

        return commandeFournisseurDao.recevoir(id);
    }

    public CommandeFournisseur annuler(Long id) {
        commandeFournisseurDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));
        return commandeFournisseurDao.annuler(id);
    }

    public void supprimer(Long id) {
        commandeFournisseurDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));
        commandeFournisseurDao.supprimer(id);
    }
}
