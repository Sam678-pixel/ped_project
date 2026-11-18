package fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection;

import java.util.List;

/** Répartition ajustée soumise par le responsable de présélection (RG-31). */
public class RepartirPreselectionRequest {

    private final String idOffre;
    private final List<AffectationPreselection> affectations;

    public RepartirPreselectionRequest(String idOffre,
                                       List<AffectationPreselection> affectations) {
        this.idOffre = idOffre;
        this.affectations = affectations == null ? List.of() : List.copyOf(affectations);
    }

    public String getIdOffre() { return idOffre; }
    public List<AffectationPreselection> getAffectations() { return affectations; }
}
