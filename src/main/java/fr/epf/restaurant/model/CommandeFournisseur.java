package fr.epf.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;

public class CommandeFournisseur {
    private Long id;
    private Long fournisseurId;
    private LocalDateTime dateCommande;
    private CommandeFournisseurStatut statut;
    private List<LigneCommandeFournisseur> lignes;

    public CommandeFournisseur() {
    }

    public CommandeFournisseur(Long id, Long fournisseurId,
        LocalDateTime dateCommande, CommandeFournisseurStatut statut,
        List<LigneCommandeFournisseur> lignes) {
        this.id = id;
        this.fournisseurId = fournisseurId;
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

    public Long getFournisseurId() {
        return fournisseurId;
    }

    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public CommandeFournisseurStatut getStatut() {
        return statut;
    }

    public void setStatut(CommandeFournisseurStatut statut) {
        this.statut = statut;
    }

    public List<LigneCommandeFournisseur> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommandeFournisseur> lignes) {
        this.lignes = lignes;
    }
}
