package fonea.ped.entity.exceptions;

/** Le lot de présélection n'est pas affecté à l'agent qui tente de le valider (RG-33). */
public class LotPreselectionNonAffecteException extends DomaineException {

    public LotPreselectionNonAffecteException(String idLot, String idAgent) {
        super("Le lot de présélection " + idLot + " n'est pas affecté à l'agent "
                + idAgent + ".");
    }
}

