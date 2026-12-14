package fonea.ped.usecase.offres;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.LotsPreselectionNonValidesException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.exceptions.RepartitionPreselectionInvalideException;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;

/**
 * Validation de la prÃ©sÃ©lection d'une offre entiÃ¨re par le responsable
 * (RG-34, RG-35, RG-37).
 *
 * <p>Tous les lots doivent Ãªtre validÃ©s. La date de validation fixe le point
 * de dÃ©part de la validitÃ© de trois mois (RG-38).</p>
 */
@Service
@Transactional
public class ValiderPreselectionOffreUseCase {

    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;
    private final PreselectionRepository preselectionRepository;

    public ValiderPreselectionOffreUseCase(
            OffreRepository offreRepository,
            ServiceClotureOffres serviceClotureOffres,
            PreselectionRepository preselectionRepository) {
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
        this.preselectionRepository = preselectionRepository;
    }

    public List<Preselection> executer(String idOffre) {
        OffresStages offre = offreRepository.trouverParId(idOffre)
                .orElseThrow(() -> new OffreIntrouvableException(idOffre));
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(idOffre);
        }

        List<LotPreselection> lots = preselectionRepository.trouverLotsParOffre(idOffre);
        if (lots.isEmpty()) {
            throw new RepartitionPreselectionInvalideException(
                    "Aucun lot n'a Ã©tÃ© rÃ©parti pour l'offre " + idOffre + ".");
        }
        long restants = lots.stream().filter(lot -> !lot.estValide()).count();
        if (restants > 0) {
            throw new LotsPreselectionNonValidesException(idOffre, restants);
        }

        LocalDate dateValidation = LocalDate.now();
        List<Preselection> resultat = new ArrayList<>();
        for (Preselection preselection : preselectionRepository.trouverParOffre(idOffre)) {
            if (preselection.getStatutPreselection() == StatutCandidature.PRESELECTIONNEE
                    && !preselection.estValidee()) {
                preselection.valider(dateValidation);
                preselectionRepository.sauvegarder(preselection);
            }
            resultat.add(preselection);
        }
        return resultat;
    }
}



