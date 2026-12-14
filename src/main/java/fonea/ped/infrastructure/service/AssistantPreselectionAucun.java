package fonea.ped.infrastructure.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fonea.ped.usecase.preselection.AssistantPreselection;

/**
 * ImplÃ©mentation neutre de l'assistant de prÃ©sÃ©lection (RG-36).
 *
 * <p>Aucun service externe n'est configurÃ© : le port ne renvoie jamais de
 * suggestion et ne participe Ã  aucune transition de statut.</p>
 */
@Service
public class AssistantPreselectionAucun implements AssistantPreselection {

    @Override
    public Optional<String> suggererRepartition(String idOffre,
                                                List<String> idCandidatures) {
        return Optional.empty();
    }
}


