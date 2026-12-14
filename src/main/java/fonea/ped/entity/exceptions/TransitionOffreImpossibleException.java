package fonea.ped.entity.exceptions;

import fonea.ped.entity.Offres.StatutOffre;

/** Transition de statut non autorisée par le cycle de vie d'une offre (RG-10). */
public class TransitionOffreImpossibleException extends DomaineException {

    public TransitionOffreImpossibleException(String idOffre, StatutOffre statut,
                                              String action) {
        super("L'offre " + idOffre + " ne peut pas être " + action
                + " depuis le statut " + statut + ".");
    }
}

