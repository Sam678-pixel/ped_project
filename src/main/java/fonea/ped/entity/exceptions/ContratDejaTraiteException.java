package fonea.ped.entity.exceptions;

import fonea.ped.entity.insertion.StatutContrat;

/**
 * Le diplômé a déjà répondu au contrat (accepté ou refusé) : une réponse ne
 * peut être donnée qu'une seule fois (RG-52).
 */
public class ContratDejaTraiteException extends DomaineException {

    public ContratDejaTraiteException(String idContrat, StatutContrat statut) {
        super("Le contrat " + idContrat + " a déjà reçu une réponse (statut : "
                + statut + ").");
    }
}

