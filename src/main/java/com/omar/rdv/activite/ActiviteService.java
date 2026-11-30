package com.omar.rdv.activite;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActiviteService {

    private final ActiviteRepository activiteRepository;

    @Transactional(readOnly = true)
    public ActiviteResponse consulter(Long prestataireId) {
        return ActiviteResponse.depuis(trouver(prestataireId));
    }

    @Transactional
    public ActiviteResponse modifier(Long prestataireId, ModificationActiviteRequest request) {
        Activite activite = trouver(prestataireId);

        // Le slug ne doit être vérifié que s'il change (sinon on se bloquerait soi-même)
        boolean slugModifie = !activite.getSlug().equals(request.slug());
        if (slugModifie && activiteRepository.existsBySlug(request.slug())) {
            throw new SlugDejaUtiliseException(request.slug());
        }

        activite.setNom(request.nom());
        activite.setSlug(request.slug());
        activite.setTelephone(request.telephone());
        activite.setAdresse(request.adresse());
        activite.setFuseauHoraire(request.fuseauHoraire());
        activite.setDevise(request.devise());
        activite.setDelaiMinimumReservationMinutes(request.delaiMinimumReservationMinutes());
        activite.setHorizonReservationJours(request.horizonReservationJours());
        activite.setPasCreneauxMinutes(request.pasCreneauxMinutes());
        activite.setDelaiAnnulationHeures(request.delaiAnnulationHeures());

        return ActiviteResponse.depuis(activite);
    }

    private Activite trouver(Long prestataireId) {
        return activiteRepository.findByPrestataireId(prestataireId)
                .orElseThrow(ActiviteIntrouvableException::new);
    }
}
