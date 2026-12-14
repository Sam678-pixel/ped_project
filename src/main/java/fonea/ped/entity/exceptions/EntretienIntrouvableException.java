package fonea.ped.entity.exceptions;

/** L'entretien demandé n'existe pas. */
public class EntretienIntrouvableException extends DomaineException {

    public EntretienIntrouvableException(String idEntretien) {
        super("L'entretien " + idEntretien + " est introuvable.");
    }
}

