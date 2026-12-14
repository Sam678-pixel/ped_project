package fonea.ped.entity.exceptions;

public class AucunCritereAssocieException extends DomaineException {
    public AucunCritereAssocieException() {
        super("Au moins un critère doit être associé à l'offre.");
    }
}

