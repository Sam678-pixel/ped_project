package fonea.ped.useCase.useCaseOffres.UseCaseOffres.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.exceptions.ConflitVersionException;
import fonea.ped.domain.exceptions.TransitionOffreImpossibleException;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/**
 * Clôture paresseuse (RG-18) : une offre arrivée à échéance est close dès
 * qu'elle est lue, même si la tâche planifiée n'a pas encore tourné.
 */
@Service
public class ServiceClotureOffres {

    private final OffreRepository offreRepository;

    public ServiceClotureOffres(OffreRepository offreRepository) {
        this.offreRepository = offreRepository;
    }

    @Transactional
    public OffresStages cloturerSiEcheance(OffresStages offre) {
        LocalDate aujourdHui = LocalDate.now();
        if (!offre.estEcheance(aujourdHui)) {
            return offre;
        }
        int versionAttendue = offre.getVersion();
        try {
            offre.cloturer(aujourdHui);
        } catch (TransitionOffreImpossibleException transition) {
            // Modification concurrente : on renvoie l'état réellement stocké.
            return offreRepository.trouverParId(offre.getIdOffre()).orElse(offre);
        }
        try {
            return offreRepository.mettreAJour(offre, versionAttendue);
        } catch (ConflitVersionException conflit) {
            return offreRepository.trouverParId(offre.getIdOffre()).orElse(offre);
        }
    }
}
