package fonea.ped.entity.exceptions;

/**
 * La sélection ne peut pas être annulée dans son état courant (par exemple
 * après une mise en stage, qui relève d'une annulation FONEA — RG-28).
 */
public class SelectionNonAnnulableException extends DomaineException {

    public SelectionNonAnnulableException(String idSelection, String motif) {
        super("La sélection " + idSelection + " ne peut pas être annulée : " + motif);
    }
}

