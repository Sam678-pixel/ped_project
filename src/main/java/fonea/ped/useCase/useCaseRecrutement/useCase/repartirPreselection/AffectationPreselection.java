package fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection;

import java.util.List;

/**
 * Affectation d'un lot de candidatures à un agent de présélection (RG-31).
 */
public class AffectationPreselection {

    private final String idAgent;
    private final List<String> idCandidatures;

    public AffectationPreselection(String idAgent, List<String> idCandidatures) {
        this.idAgent = idAgent;
        this.idCandidatures = idCandidatures == null ? List.of() : List.copyOf(idCandidatures);
    }

    public String getIdAgent() { return idAgent; }
    public List<String> getIdCandidatures() { return idCandidatures; }
}
