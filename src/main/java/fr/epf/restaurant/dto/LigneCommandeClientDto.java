package fr.epf.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LigneCommandeClientDto(
    @JsonProperty("platId") Long platId,
    @JsonProperty("quantite") int quantite
) { }