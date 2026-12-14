package fonea.ped.entity.exceptions;

/** L'agent doit traiter toutes les candidatures de son lot avant de le valider (RG-33). */
public class LotPreselectionIncompletException extends DomaineException {

    public LotPreselectionIncompletException(String idLot) {
        super("Le lot " + idLot + " contient encore des candidatures non traitées.");
    }
}

