package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.ClientDao;
import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.AlerteStockDto;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.LigneCommandeClientDto;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.exception.NotFoundException;
import fr.epf.restaurant.exception.StatutInvalideException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.CommandeClientStatut;
import fr.epf.restaurant.model.LigneCommandeClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommandeClientService {

    private final CommandeClientDao commandeClientDao;
    private final ClientDao clientDao;
    private final PlatDao platDao;
    private final StockService stockService;

    public CommandeClientService(CommandeClientDao commandeClientDao, ClientDao clientDao,
                                 PlatDao platDao, StockService stockService) {
        this.commandeClientDao = commandeClientDao;
        this.clientDao = clientDao;
        this.platDao = platDao;
        this.stockService = stockService;
    }

    public List<CommandeClient> getAll(String statut) {
        if (statut != null && !statut.isBlank()) {
            return commandeClientDao.getAll(statut);
        }
        return commandeClientDao.getAll();
    }

    public CommandeClient getById(Long id) {
        return commandeClientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));
    }

    public CommandeClient creer(CreerCommandeClientRequest request) {
        clientDao.getById(request.clientId())
            .orElseThrow(() -> new NotFoundException("Client introuvable : " + request.clientId()));

        for (LigneCommandeClientDto ligne : request.lignes()) {
            platDao.getById(ligne.platId())
                .orElseThrow(() -> new NotFoundException("Plat introuvable : " + ligne.platId()));
        }

        CommandeClient commande = new CommandeClient();
        commande.setClientId(request.clientId());
        commande.setDateCommande(LocalDateTime.now());
        commande.setStatut(CommandeClientStatut.EN_ATTENTE);
        CommandeClient saved = commandeClientDao.creer(commande);

        for (LigneCommandeClientDto ligne : request.lignes()) {
            commandeClientDao.saveLigne(saved.getId(), ligne.platId(), ligne.quantite());
        }

        return saved;
    }

    public PreparationResultDto preparer(Long id) {
        CommandeClient commande = commandeClientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));

        if (commande.getStatut() != CommandeClientStatut.EN_ATTENTE) {
            throw new StatutInvalideException(
                "La commande doit être EN_ATTENTE pour passer en préparation, statut actuel : " + commande.getStatut()
            );
        }

        List<LigneCommandeClient> lignes = commandeClientDao.findLignesByCommandeId(id);
        stockService.consommer(lignes);
        CommandeClient commandeMiseAJour = commandeClientDao.preparer(id);

        List<AlerteStockDto> alertes = stockService.getAlertes().stream()
            .map(i -> new AlerteStockDto(i.getId(), i.getNom(), i.getUnite(),
                i.getStockActuel(), i.getSeuilAlerte()))
            .toList();

        return new PreparationResultDto(commandeMiseAJour, alertes);
    }

    public CommandeClient servir(Long id) {
        CommandeClient commande = commandeClientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));

        if (commande.getStatut() != CommandeClientStatut.EN_PREPARATION) {
            throw new StatutInvalideException(
                "La commande doit être EN_PREPARATION pour être servie, statut actuel : " + commande.getStatut()
            );
        }

        return commandeClientDao.servir(id);
    }

    public CommandeClient annuler(Long id) {
        commandeClientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));
        return commandeClientDao.annuler(id);
    }

    public void supprimer(Long id) {
        commandeClientDao.getById(id)
            .orElseThrow(() -> new NotFoundException("Commande introuvable : " + id));
        commandeClientDao.supprimer(id);
    }
}
