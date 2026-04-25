package fr.epf.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record CreerCommandeClientRequest(
    @JsonProperty("clientId") Long clientId,
    @JsonProperty("lignes") List<LigneCommandeClientDto> lignes
) { }