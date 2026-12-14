package fonea.ped.entity.exceptions;

/**
 * Aucun entretien actif n'est planifié : la sélection ne peut pas être validée
 * (RG-39, RG-40).
 */
public class EntretienNonPlanifieException extends DomaineException {

    public EntretienNonPlanifieException(String idSelection) {
        super("Aucun entretien actif n'est planifié pour la sélection "
                + idSelection + " : l'entreprise doit d'abord planifier l'entretien.");
    }
}

