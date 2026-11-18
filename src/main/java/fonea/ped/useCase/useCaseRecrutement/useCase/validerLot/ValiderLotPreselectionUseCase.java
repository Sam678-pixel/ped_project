package fonea.ped.useCase.useCaseRecrutement.useCase.validerLot;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.exceptions.LotPreselectionDejaValideException;
import fonea.ped.domain.exceptions.LotPreselectionIncompletException;
import fonea.ped.domain.exceptions.LotPreselectionIntrouvableException;
import fonea.ped.domain.exceptions.LotPreselectionNonAffecteException;
import fonea.ped.domain.exceptions.OffreNonClotureeException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.ServiceClotureOffres;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;

/**
 * Validation d'un lot par son agent (RG-33).
 *
 * <p>L'agent doit avoir traité toutes les candidatures du lot : aucune ne peut
 * rester {@code EN_ATTENTE}. La validation est un acte humain explicite.</p>
 */
@Service
@Transactional
public class ValiderLotPreselectionUseCase {

    private final LotPreselectionRepository lotPreselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;

    public ValiderLotPreselectionUseCase(LotPreselectionRepository lotPreselectionRepository,
                                         CandidatureRepository candidatureRepository,
                                         OffreRepository offreRepository,
                                         ServiceClotureOffres serviceClotureOffres) {
        this.lotPreselectionRepository = lotPreselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
    }

    public LotPreselection executer(String idLot, String idAgent) {
        LotPreselection lot = lotPreselectionRepository.trouverParId(idLot)
                .orElseThrow(() -> new LotPreselectionIntrouvableException(idLot));

        if (!lot.getIdAgent().equals(idAgent)) {
            throw new LotPreselectionNonAffecteException(idLot, idAgent);
        }
        if (lot.estValide()) {
            throw new LotPreselectionDejaValideException(idLot);
        }

        OffresStages offre = offreRepository.trouverParId(lot.getIdOffre())
                .orElseThrow(() -> new OffreNonClotureeException(lot.getIdOffre()));
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(lot.getIdOffre());
        }

        List<String> idCandidatures = lot.getIdCandidatures();
        for (String idCandidature : idCandidatures) {
            Candidature candidature = candidatureRepository.trouverParId(idCandidature)
                    .orElseThrow(() -> new CandidatureIntrouvableException(idCandidature));
            if (candidature.getStatutCandidature() == StatutCandidature.EN_ATTENTE) {
                throw new LotPreselectionIncompletException(idLot);
            }
        }

        lot.valider(LocalDate.now());
        return lotPreselectionRepository.sauvegarder(lot);
    }
}
