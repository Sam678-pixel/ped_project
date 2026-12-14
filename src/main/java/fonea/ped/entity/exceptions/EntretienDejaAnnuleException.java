package fonea.ped.entity.exceptions;

/** L'entretien a déjà été annulé : il ne peut plus être reporté ni annulé. */
public class EntretienDejaAnnuleException extends DomaineException {

    public EntretienDejaAnnuleException(String idEntretien) {
        super("L'entretien " + idEntretien + " est déjà annulé.");
    }
}

