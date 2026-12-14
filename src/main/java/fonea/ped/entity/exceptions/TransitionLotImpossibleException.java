package fonea.ped.entity.exceptions;

/** Transition de statut non autorisée sur un lot de présélection. */
public class TransitionLotImpossibleException extends DomaineException {

    public TransitionLotImpossibleException(String message) {
        super(message);
    }
}

