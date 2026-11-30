package com.omar.rdv.activite;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ModificationActiviteRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 60)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                message = "Veuillez entrer uniquement des lettres minuscules, des chiffres et des tirets")
        String slug,
        @NotBlank @Size(max = 20) String telephone,
        @Size(max = 255) String adresse,
        @NotBlank @Size(max = 50) String fuseauHoraire,
        @NotBlank @Size(min = 3, max = 3) String devise,
        @NotNull @Min(0) @Max(2880) Integer delaiMinimumReservationMinutes,
        @NotNull @Min(1) @Max(365) Integer horizonReservationJours,
        @NotNull Integer pasCreneauxMinutes,
        @NotNull @Min(0) @Max(168) Integer delaiAnnulationHeures
) {

    private static final Set<Integer> PAS_AUTORISES = Set.of(5, 10, 15, 30, 60);

    @AssertTrue(message = "Le pas des créneaux doit être 5, 10, 15, 30 ou 60 minutes")
    public boolean isPasCreneauxValide() {
        return pasCreneauxMinutes == null || PAS_AUTORISES.contains(pasCreneauxMinutes);
    }
}
