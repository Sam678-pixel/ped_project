package fonea.ped.usecase.offres;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.LotPreselectionDejaValideException;
import fonea.ped.entity.exceptions.LotPreselectionIncompletException;
import fonea.ped.entity.exceptions.LotPreselectionIntrouvableException;
import fonea.ped.entity.exceptions.LotPreselectionNonAffecteException;
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;

/**
 * Validation d'un lot par son agent (RG-33).
 *
 * <p>L'agent doit avoir traitÃ© toutes les candidatures du lot : aucune ne peut
 * rester {@code EN_ATTENTE}. La validation est un acte humain explicite.</p>
 */
@Service
@Transactional
public class ValiderLotPreselectionUseCase {

    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;

    public ValiderLotPreselectionUseCase(PreselectionRepository preselectionRepository,
                                         CandidatureRepository candidatureRepository,
                                         OffreRepository offreRepository,
                                         ServiceClotureOffres serviceClotureOffres) {
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
    }

    public LotPreselection executer(String idLot, String idAgent) {
        LotPreselection lot = preselectionRepository.trouverLotParId(idLot)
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
        return preselectionRepository.sauvegarder(lot);
    }
}




