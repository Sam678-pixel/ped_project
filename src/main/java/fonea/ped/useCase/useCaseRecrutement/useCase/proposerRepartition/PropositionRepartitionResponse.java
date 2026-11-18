package fonea.ped.useCase.useCaseRecrutement.useCase.proposerRepartition;

import java.util.List;

import fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection.AffectationPreselection;

/**
 * Proposition de répartition équitable (RG-32). Elle n'est pas enregistrée :
 * seule la répartition ajustée par le responsable l'est.
 */
public class PropositionRepartitionResponse {

    private final String idOffre;
    private final List<AffectationPreselection> affectations;
    private final String suggestionAssistant;

    public PropositionRepartitionResponse(String idOffre,
                                          List<AffectationPreselection> affectations,
                                          String suggestionAssistant) {
        this.idOffre = idOffre;
        this.affectations = affectations == null ? List.of() : List.copyOf(affectations);
        this.suggestionAssistant = suggestionAssistant;
    }

    public String getIdOffre() { return idOffre; }
    public List<AffectationPreselection> getAffectations() { return affectations; }

    /** Suggestion facultative de l'assistant IA (RG-36), sans effet sur le statut. */
    public String getSuggestionAssistant() { return suggestionAssistant; }
}
