package fonea.ped.entity.exceptions;

/** La sélection a déjà été annulée (RG-28). */
public class SelectionDejaAnnuleeException extends DomaineException {

    public SelectionDejaAnnuleeException(String idSelection) {
        super("La sélection " + idSelection + " est déjà annulée.");
    }
}

