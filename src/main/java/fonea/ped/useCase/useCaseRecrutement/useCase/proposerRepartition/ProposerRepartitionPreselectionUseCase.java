package fonea.ped.useCase.useCaseRecrutement.useCase.proposerRepartition;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.AucunAgentPreselectionException;
import fonea.ped.domain.exceptions.OffreIntrouvableException;
import fonea.ped.domain.exceptions.OffreNonClotureeException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.securite.AgentFonea;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.ServiceClotureOffres;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.AssistantPreselection;
import fonea.ped.useCase.useCaseRecrutement.service.CandidaturesDeLOffre;
import fonea.ped.useCase.useCaseRecrutement.service.EquipePreselection;
import fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection.AffectationPreselection;

/**
 * Proposition automatique d'une répartition équitable (RG-30, RG-32).
 *
 * <p>La proposition est calculée à la demande et n'est pas enregistrée : le
 * responsable l'ajuste puis appelle la répartition. L'offre doit être close
 * (RG-30).</p>
 */
@Service
@Transactional(readOnly = true)
public class ProposerRepartitionPreselectionUseCase {

    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;
    private final CandidaturesDeLOffre candidaturesDeLOffre;
    private final EquipePreselection equipePreselection;
    private final AssistantPreselection assistantPreselection;

    public ProposerRepartitionPreselectionUseCase(
            OffreRepository offreRepository,
            ServiceClotureOffres serviceClotureOffres,
            CandidaturesDeLOffre candidaturesDeLOffre,
            EquipePreselection equipePreselection,
            AssistantPreselection assistantPreselection) {
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
        this.candidaturesDeLOffre = candidaturesDeLOffre;
        this.equipePreselection = equipePreselection;
        this.assistantPreselection = assistantPreselection;
    }

    public PropositionRepartitionResponse executer(String idOffre) {
        OffresStages offre = offreRepository.trouverParId(idOffre)
                .orElseThrow(() -> new OffreIntrouvableException(idOffre));
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(idOffre);
        }

        List<Candidature> candidatures = candidaturesDeLOffre.enAttente(idOffre);
        List<AgentFonea> agents = equipePreselection.agents();
        if (agents.isEmpty()) {
            throw new AucunAgentPreselectionException();
        }

        List<AffectationPreselection> affectations = repartirEquitablement(
                candidatures, agents);

        List<String> ids = candidatures.stream()
                .map(Candidature::getIdCandidature)
                .toList();
        String suggestion = assistantPreselection
                .suggererRepartition(idOffre, ids)
                .orElse(null);

        return new PropositionRepartitionResponse(idOffre, affectations, suggestion);
    }

    /** Répartition contiguë équilibrée : l'écart entre lots est au plus de 1. */
    private static List<AffectationPreselection> repartirEquitablement(
            List<Candidature> candidatures, List<AgentFonea> agents) {

        List<AffectationPreselection> affectations = new ArrayList<>();
        int total = candidatures.size();
        int nombreAgents = agents.size();
        int base = total / nombreAgents;
        int reste = total % nombreAgents;
        int index = 0;

        for (int i = 0; i < nombreAgents; i++) {
            int taille = base + (i < reste ? 1 : 0);
            if (taille == 0) {
                continue;
            }
            List<String> ids = new ArrayList<>(taille);
            for (int j = 0; j < taille; j++) {
                ids.add(candidatures.get(index++).getIdCandidature());
            }
            affectations.add(new AffectationPreselection(
                    agents.get(i).getIdAgent(), ids));
        }
        return affectations;
    }
}
