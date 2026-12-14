package fonea.ped.usecase.utilisateur;

import fonea.ped.entity.securite.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'usage et orchestration liÃ©s aux utilisateurs internes (module A).
 */
@Service
@Transactional
public class UtilisateurUseCase {

    private final UtilisateurRepository utilisateurRepository;
    private final AgentFoneaRepository agentFoneaRepository;

    public UtilisateurUseCase(UtilisateurRepository utilisateurRepository,
                              AgentFoneaRepository agentFoneaRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.agentFoneaRepository = agentFoneaRepository;
    }
}
