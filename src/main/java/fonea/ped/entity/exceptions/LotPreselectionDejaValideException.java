package fonea.ped.entity.exceptions;

/** Le lot a déjà été validé par son agent. */
public class LotPreselectionDejaValideException extends DomaineException {

    public LotPreselectionDejaValideException(String idLot) {
        super("Le lot de présélection " + idLot + " est déjà validé.");
    }
}

