package fonea.ped.useCase.useCaseRecrutement.ports;

import java.util.List;
import java.util.Optional;

/**
 * Port d'assistance à la présélection (RG-36).
 *
 * <p>L'assistant est strictement facultatif : il ne modifie aucun statut et
 * son absence n'empêche pas le fonctionnement du système. Toute décision reste
 * humaine.</p>
 */
public interface AssistantPreselection {

    /**
     * @return une suggestion libre, ou {@link Optional#empty()} si aucun
     *         assistant n'est configuré.
     */
    Optional<String> suggererRepartition(String idOffre, List<String> idCandidatures);
}
