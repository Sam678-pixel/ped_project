package fonea.ped.usecase.preselection;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.AucunAgentPreselectionException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.preselection.AssistantPreselection;
import fonea.ped.usecase.candidature.CandidaturesDeLOffre;
import fonea.ped.usecase.preselection.EquipePreselection;
import fonea.ped.usecase.preselection.AffectationPreselection;

/**
 * Proposition automatique d'une rÃ©partition Ã©quitable (RG-30, RG-32).
 *
 * <p>La proposition est calculÃ©e Ã  la demande et n'est pas enregistrÃ©e : le
 * responsable l'ajuste puis appelle la rÃ©partition. L'offre doit Ãªtre close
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

    /** RÃ©partition contiguÃ« Ã©quilibrÃ©e : l'Ã©cart entre lots est au plus de 1. */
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



