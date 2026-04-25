package fr.epf.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;

public class CommandeClient {
    private Long id;
    private Long clientId;
    private LocalDateTime dateCommande;
    private CommandeClientStatut statut;
    private List<LigneCommandeClient> lignes;

    public CommandeClient() {
    }

    public CommandeClient(Long id, Long clientId,
        LocalDateTime dateCommande, CommandeClientStatut statut,
        List<LigneCommandeClient> lignes) {
        this.id = id;
        this.clientId = clientId;
        this.dateCommande = dateCommande;
        this.statut = statut;
        this.lignes = lignes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public CommandeClientStatut getStatut() {
        return statut;
    }

    public void setStatut(CommandeClientStatut statut) {
        this.statut = statut;
    }

    public List<LigneCommandeClient> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommandeClient> lignes) {
        this.lignes = lignes;
    }
}
