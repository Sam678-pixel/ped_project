package fonea.ped.infrastructure.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fonea.ped.useCase.useCaseRecrutement.ports.AssistantPreselection;

/**
 * Implémentation neutre de l'assistant de présélection (RG-36).
 *
 * <p>Aucun service externe n'est configuré : le port ne renvoie jamais de
 * suggestion et ne participe à aucune transition de statut.</p>
 */
@Service
public class AssistantPreselectionAucun implements AssistantPreselection {

    @Override
    public Optional<String> suggererRepartition(String idOffre,
                                                List<String> idCandidatures) {
        return Optional.empty();
    }
}
