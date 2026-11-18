package fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.OffreIntrouvableException;
import fonea.ped.domain.exceptions.OffreNonClotureeException;
import fonea.ped.domain.exceptions.RepartitionPreselectionInvalideException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.ServiceClotureOffres;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.CandidaturesDeLOffre;
import fonea.ped.useCase.useCaseRecrutement.service.EquipePreselection;

/**
 * Enregistrement de la répartition ajustée par le responsable (RG-31, RG-32).
 *
 * <p>Chaque affectation devient un lot confié à un agent de présélection. La
 * répartition n'est possible qu'après la clôture de l'offre (RG-30) et avant
 * toute décision de présélection.</p>
 */
@Service
@Transactional
public class RepartirPreselectionUseCase {

    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;
    private final CandidaturesDeLOffre candidaturesDeLOffre;
    private final EquipePreselection equipePreselection;
    private final LotPreselectionRepository lotPreselectionRepository;
    private final PreselectionRepository preselectionRepository;

    public RepartirPreselectionUseCase(
            OffreRepository offreRepository,
            ServiceClotureOffres serviceClotureOffres,
            CandidaturesDeLOffre candidaturesDeLOffre,
            EquipePreselection equipePreselection,
            LotPreselectionRepository lotPreselectionRepository,
            PreselectionRepository preselectionRepository) {
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
        this.candidaturesDeLOffre = candidaturesDeLOffre;
        this.equipePreselection = equipePreselection;
        this.lotPreselectionRepository = lotPreselectionRepository;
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
                    "La présélection de l'offre " + idOffre
                            + " a déjà commencé : la répartition ne peut plus être modifiée.");
        }
        if (request.getAffectations().isEmpty()) {
            throw new RepartitionPreselectionInvalideException(
                    "La répartition doit contenir au moins un lot.");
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
                        "L'agent " + idAgent + " n'appartient pas à l'équipe de présélection.");
            }
            if (!agents.add(idAgent)) {
                throw new RepartitionPreselectionInvalideException(
                        "L'agent " + idAgent + " apparaît dans plusieurs lots.");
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
                                    + " est affectée à plusieurs lots.");
                }
            }
        }
        if (!affectees.equals(attendues)) {
            throw new RepartitionPreselectionInvalideException(
                    "Toutes les candidatures en attente de l'offre " + idOffre
                            + " doivent être réparties.");
        }

        lotPreselectionRepository.supprimerParOffre(idOffre);
        List<LotPreselection> lots = new ArrayList<>();
        for (AffectationPreselection affectation : request.getAffectations()) {
            LotPreselection lot = new LotPreselection(
                    lotPreselectionRepository.prochainId(),
                    idOffre,
                    affectation.getIdAgent(),
                    affectation.getIdCandidatures().size(),
                    affectation.getIdCandidatures());
            lots.add(lotPreselectionRepository.sauvegarder(lot));
        }
        return new RepartirPreselectionResponse(idOffre, lots);
    }
}
