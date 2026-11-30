package com.omar.rdv.activite;

public record ActiviteResponse(
        String nom,
        String slug,
        String telephone,
        String adresse,
        String fuseauHoraire,
        String devise,
        int delaiMinimumReservationMinutes,
        int horizonReservationJours,
        int pasCreneauxMinutes,
        int delaiAnnulationHeures
) {

    public static ActiviteResponse depuis(Activite activite) {
        return new ActiviteResponse(
                activite.getNom(),
                activite.getSlug(),
                activite.getTelephone(),
                activite.getAdresse(),
                activite.getFuseauHoraire(),
                activite.getDevise(),
                activite.getDelaiMinimumReservationMinutes(),
                activite.getHorizonReservationJours(),
                activite.getPasCreneauxMinutes(),
                activite.getDelaiAnnulationHeures()
        );
    }
}
