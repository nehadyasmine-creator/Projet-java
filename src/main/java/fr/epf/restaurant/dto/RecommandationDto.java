package fr.epf.restaurant.dto;

import java.math.BigDecimal;

public record RecommandationDto(
    Long ingredientId,
    Long fournisseurId,
    String fournisseurNom,
    BigDecimal prixUnitaire,
    int quantiteRecommandee
) {
}
