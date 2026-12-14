package fonea.ped.entity.exceptions;

/** La présélection d'une offre ne peut commencer qu'après sa clôture (RG-30). */
public class OffreNonClotureeException extends DomaineException {

    public OffreNonClotureeException(String idOffre) {
        super("La présélection de l'offre " + idOffre
                + " ne peut commencer qu'après sa clôture.");
    }
}

