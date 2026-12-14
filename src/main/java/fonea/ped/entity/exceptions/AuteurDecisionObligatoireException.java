package fonea.ped.entity.exceptions;

/** Toute décision sur une candidature doit enregistrer son auteur (RG-29). */
public class AuteurDecisionObligatoireException extends DomaineException {

    public AuteurDecisionObligatoireException() {
        super("L'auteur de la décision sur la candidature est obligatoire.");
    }
}

