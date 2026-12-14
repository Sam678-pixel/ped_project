package fonea.ped.entity.exceptions;

/** Tous les lots de l'offre ne sont pas encore validés (RG-34). */
public class LotsPreselectionNonValidesException extends DomaineException {

    public LotsPreselectionNonValidesException(String idOffre, long restants) {
        super("La présélection de l'offre " + idOffre + " ne peut être validée : "
                + restants + " lot(s) ne sont pas encore validés.");
    }
}

