package fonea.ped.useCase.useCaseOffres.UseCaseOffres.cloturerOffres;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.exceptions.ConflitVersionException;
import fonea.ped.domain.exceptions.TransitionOffreImpossibleException;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/**
 * Clôture automatique des offres arrivées à leur date de clôture (RG-18).
 * Utilisé par la tâche planifiée quotidienne.
 */
@Service
@Transactional
public class CloturerOffresUseCase {

    private final OffreRepository offreRepository;

    public CloturerOffresUseCase(OffreRepository offreRepository) {
        this.offreRepository = offreRepository;
    }

    public int executer() {
        return executer(LocalDate.now());
    }

    /** @return le nombre d'offres effectivement clôturées. */
    public int executer(LocalDate date) {
        List<OffresStages> offres = offreRepository.trouverACloturer(date);
        int cloturees = 0;
        for (OffresStages offre : offres) {
            int versionAttendue = offre.getVersion();
            try {
                offre.cloturer(date);
                offreRepository.mettreAJour(offre, versionAttendue);
                cloturees++;
            } catch (ConflitVersionException conflit) {
                // Une modification concurrente a déjà fait avancer la version :
                // la prochaine exécution ou la lecture suivante la clôturera.
            } catch (TransitionOffreImpossibleException transition) {
                // Le statut a changé entre la requête et la clôture ; on continue
                // avec les autres offres.
            }
        }
        return cloturees;
    }
}
