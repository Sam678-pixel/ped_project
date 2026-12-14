package fonea.ped.entity.exceptions;

/** Lot de présélection introuvable. */
public class LotPreselectionIntrouvableException extends DomaineException {

    public LotPreselectionIntrouvableException(String idLot) {
        super("Le lot de présélection " + idLot + " est introuvable.");
    }
}

