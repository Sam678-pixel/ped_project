package fonea.ped.usecase.preselection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.exceptions.RepartitionPreselectionInvalideException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.candidature.CandidaturesDeLOffre;
import fonea.ped.usecase.preselection.EquipePreselection;

/**
 * Enregistrement de la rÃ©partition ajustÃ©e par le responsable (RG-31, RG-32).
 *
 * <p>Chaque affectation devient un lot confiÃ© Ã  un agent de prÃ©sÃ©lection. La
 * rÃ©partition n'est possible qu'aprÃ¨s la clÃ´ture de l'offre (RG-30) et avant
 * toute dÃ©cision de prÃ©sÃ©lection.</p>
 */
@Service
@Transactional
public class RepartirPreselectionUseCase {

    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;
    private final CandidaturesDeLOffre candidaturesDeLOffre;
    private final EquipePreselection equipePreselection;
    private final PreselectionRepository preselectionRepository;

    public RepartirPreselectionUseCase(
            OffreRepository offreRepository,
            ServiceClotureOffres serviceClotureOffres,
            CandidaturesDeLOffre candidaturesDeLOffre,
            EquipePreselection equipePreselection,
            PreselectionRepository preselectionRepository) {
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
        this.candidaturesDeLOffre = candidaturesDeLOffre;
        this.equipePreselection = equipePreselection;
        this.preselectionRepository = preselectionRepository;
    }

    public RepartirPreselectionResponse executer(RepartirPreselectionRequest request) {
        String idOffre = request.getIdOffre();
        OffresStages offre = offreRepository.trouverParId(idOffre)
                .orElseThrow(() -> new OffreIntrouvableException(idOffre));
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(idOffre);
        }
        if (!preselectionRepository.trouverParOffre(idOffre).isEmpty()) {
            throw new RepartitionPreselectionInvalideException(
                    "La prÃ©sÃ©lection de l'offre " + idOffre
                            + " a dÃ©jÃ  commencÃ© : la rÃ©partition ne peut plus Ãªtre modifiÃ©e.");
        }
        if (request.getAffectations().isEmpty()) {
            throw new RepartitionPreselectionInvalideException(
                    "La rÃ©partition doit contenir au moins un lot.");
        }

        List<Candidature> enAttente = candidaturesDeLOffre.enAttente(idOffre);
        Set<String> attendues = new HashSet<>();
        for (Candidature candidature : enAttente) {
            attendues.add(candidature.getIdCandidature());
        }

        Set<String> affectees = new HashSet<>();
        Set<String> agents = new HashSet<>();
        for (AffectationPreselection affectation : request.getAffectations()) {
            String idAgent = affectation.getIdAgent();
            if (idAgent == null || idAgent.isBlank()
                    || !equipePreselection.estAgentDePreselection(idAgent)) {
                throw new RepartitionPreselectionInvalideException(
                        "L'agent " + idAgent + " n'appartient pas Ã  l'Ã©quipe de prÃ©sÃ©lection.");
            }
            if (!agents.add(idAgent)) {
                throw new RepartitionPreselectionInvalideException(
                        "L'agent " + idAgent + " apparaÃ®t dans plusieurs lots.");
            }
            if (affectation.getIdCandidatures().isEmpty()) {
                throw new RepartitionPreselectionInvalideException(
                        "Le lot de l'agent " + idAgent + " est vide.");
            }
            for (String idCandidature : affectation.getIdCandidatures()) {
                if (!attendues.contains(idCandidature)) {
                    throw new RepartitionPreselectionInvalideException(
                            "La candidature " + idCandidature
                                    + " n'est pas en attente pour l'offre " + idOffre + ".");
                }
                if (!affectees.add(idCandidature)) {
                    throw new RepartitionPreselectionInvalideException(
                            "La candidature " + idCandidature
                                    + " est affectÃ©e Ã  plusieurs lots.");
                }
            }
        }
        if (!affectees.equals(attendues)) {
            throw new RepartitionPreselectionInvalideException(
                    "Toutes les candidatures en attente de l'offre " + idOffre
                            + " doivent Ãªtre rÃ©parties.");
        }

        preselectionRepository.supprimerLotsParOffre(idOffre);
        List<LotPreselection> lots = new ArrayList<>();
        for (AffectationPreselection affectation : request.getAffectations()) {
            LotPreselection lot = new LotPreselection(
                    preselectionRepository.prochainIdLot(),
                    idOffre,
                    affectation.getIdAgent(),
                    affectation.getIdCandidatures().size(),
                    affectation.getIdCandidatures());
            lots.add(preselectionRepository.sauvegarder(lot));
        }
        return new RepartirPreselectionResponse(idOffre, lots);
    }
}



