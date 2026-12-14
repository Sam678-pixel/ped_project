package fonea.ped.entity.exceptions;

/** Document de candidature invalide, absent ou non conforme (RG-23). */
public class DocumentInvalideException extends DomaineException {

    public DocumentInvalideException(String message) {
        super(message);
    }
}

