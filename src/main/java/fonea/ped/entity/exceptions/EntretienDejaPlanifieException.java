package fonea.ped.entity.exceptions;

/**
 * Un entretien actif existe déjà pour la sélection concernée (RG-40).
 * L'entreprise doit le reporter ou l'annuler plutôt que d'en créer un second.
 */
public class EntretienDejaPlanifieException extends DomaineException {

    public EntretienDejaPlanifieException(String idSelection) {
        super("Un entretien est déjà planifié pour la sélection " + idSelection + ".");
    }
}

