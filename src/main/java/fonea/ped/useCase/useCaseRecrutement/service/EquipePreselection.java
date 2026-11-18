package fonea.ped.useCase.useCaseRecrutement.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import fonea.ped.domain.securite.AgentFonea;
import fonea.ped.domain.securite.Utilisateur;
import fonea.ped.useCase.useCaseSecurite.AgentFoneaRepository;
import fonea.ped.useCase.useCaseSecurite.UtilisateurRepository;

/**
 * Équipe de présélection (RG-31).
 *
 * <p>Il n'existe pas de table d'équipe : l'équipe est constituée de tous les
 * agents dont le compte porte le rôle {@code ROL_AGENT_PRESELECTION}.</p>
 */
@Service
public class EquipePreselection {

    public static final String ROLE_AGENT_PRESELECTION = "ROL_AGENT_PRESELECTION";

    private final UtilisateurRepository utilisateurRepository;
    private final AgentFoneaRepository agentFoneaRepository;

    public EquipePreselection(UtilisateurRepository utilisateurRepository,
                              AgentFoneaRepository agentFoneaRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.agentFoneaRepository = agentFoneaRepository;
    }

    /** @return les agents de présélection disponibles, triés par identifiant. */
    public List<AgentFonea> agents() {
        Set<String> idUtilisateurs = utilisateurRepository.trouverTous().stream()
                .filter(utilisateur -> ROLE_AGENT_PRESELECTION
                        .equals(utilisateur.getIdRole()))
                .map(Utilisateur::getIdUtilisateur)
                .collect(Collectors.toSet());

        return agentFoneaRepository.trouverTous().stream()
                .filter(agent -> idUtilisateurs.contains(agent.getIdUtilisateur()))
                .sorted((a, b) -> String.valueOf(a.getIdAgent())
                        .compareTo(String.valueOf(b.getIdAgent())))
                .toList();
    }

    public boolean estAgentDePreselection(String idAgent) {
        return agents().stream()
                .anyMatch(agent -> agent.getIdAgent().equals(idAgent));
    }
}
