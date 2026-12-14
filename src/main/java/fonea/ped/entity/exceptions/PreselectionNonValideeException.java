package fonea.ped.entity.exceptions;

/** La présélection de l'offre n'est pas encore validée par le responsable (RG-34, RG-35). */
public class PreselectionNonValideeException extends DomaineException {

    public PreselectionNonValideeException(String idOffre) {
        super("La présélection de l'offre " + idOffre + " n'est pas encore validée.");
    }

    private PreselectionNonValideeException(String message, boolean direct) {
        super(message);
    }

    /** Variante utilisée lorsqu'on ne dispose que de l'identifiant de présélection. */
    public static PreselectionNonValideeException pourPreselection(String idPreselection) {
        return new PreselectionNonValideeException(
                "La présélection " + idPreselection + " n'est pas encore validée.", true);
    }
}

