package fr.epf.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record CreerCommandeFournisseurRequest(
    @JsonProperty("fournisseurId") Long fournisseurId,
    @JsonProperty("lignes") List<LigneCommandeFournisseurDto> lignes
) { }