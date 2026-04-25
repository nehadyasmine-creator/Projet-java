package fr.epf.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record LigneCommandeFournisseurDto(
    @JsonProperty("ingredientId") Long ingredientId,
    @JsonProperty("quantite") double quantite,
    @JsonProperty("prixUnitaire") BigDecimal prixUnitaire
) { }