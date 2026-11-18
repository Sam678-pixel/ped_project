package fonea.ped.useCase.useCaseRecrutement.useCase.validerOffre;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.LotsPreselectionNonValidesException;
import fonea.ped.domain.exceptions.OffreIntrouvableException;
import fonea.ped.domain.exceptions.OffreNonClotureeException;
import fonea.ped.domain.exceptions.RepartitionPreselectionInvalideException;
import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.ServiceClotureOffres;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;

/**
 * Validation de la présélection d'une offre entière par le responsable
 * (RG-34, RG-35, RG-37).
 *
 * <p>Tous les lots doivent être validés. La date de validation fixe le point
 * de départ de la validité de trois mois (RG-38).</p>
 */
@Service
@Transactional
public class ValiderPreselectionOffreUseCase {

    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;
    private final LotPreselectionRepository lotPreselectionRepository;
    private final PreselectionRepository preselectionRepository;

    public ValiderPreselectionOffreUseCase(
            OffreRepository offreRepository,
            ServiceClotureOffres serviceClotureOffres,
            LotPreselectionRepository lotPreselectionRepository,
            PreselectionRepository preselectionRepository) {
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
        this.lotPreselectionRepository = lotPreselectionRepository;
        this.preselectionRepository = preselectionRepository;
    }

    public List<Preselection> executer(String idOffre) {
        OffresStages offre = offreRepository.trouverParId(idOffre)
                .orElseThrow(() -> new OffreIntrouvableException(idOffre));
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(idOffre);
        }

        List<LotPreselection> lots = lotPreselectionRepository.trouverParOffre(idOffre);
        if (lots.isEmpty()) {
            throw new RepartitionPreselectionInvalideException(
                    "Aucun lot n'a été réparti pour l'offre " + idOffre + ".");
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
