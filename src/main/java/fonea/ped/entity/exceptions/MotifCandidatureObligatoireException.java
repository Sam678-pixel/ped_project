package fonea.ped.entity.exceptions;

/** Toute annulation ou tout rejet doit porter un motif (RG-29). */
public class MotifCandidatureObligatoireException extends DomaineException {

    public MotifCandidatureObligatoireException() {
        super("Le motif de la décision sur la candidature est obligatoire.");
    }
}

