package fonea.ped.entity.exceptions;

import fonea.ped.entity.recrutement.StatutCandidature;

/** Transition de statut non autorisée pour une candidature. */
public class TransitionCandidatureImpossibleException extends DomaineException {

    public TransitionCandidatureImpossibleException(StatutCandidature actuel,
                                                    StatutCandidature cible) {
        super("La candidature ne peut pas passer du statut " + actuel
                + " au statut " + cible + ".");
    }

    public TransitionCandidatureImpossibleException(String message) {
        super(message);
    }
}

