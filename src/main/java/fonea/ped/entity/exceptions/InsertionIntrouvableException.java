package fonea.ped.entity.exceptions;

/** L'insertion demandée est introuvable. */
public class InsertionIntrouvableException extends DomaineException {

    public InsertionIntrouvableException(String idInsertion) {
        super("L'insertion avec l'id " + idInsertion + " est introuvable.");
    }
}

