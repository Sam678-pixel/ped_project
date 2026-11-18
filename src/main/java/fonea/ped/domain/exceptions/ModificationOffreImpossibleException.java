package fonea.ped.domain.exceptions;

import fonea.ped.domain.Offres.StatutOffre;

/** Une offre n'est modifiable qu'en Brouillon, En_attente ou Suspendue (RG-13). */
public class ModificationOffreImpossibleException extends DomaineException {

    public ModificationOffreImpossibleException(String idOffre, StatutOffre statut) {
        super("L'offre " + idOffre + " n'est pas modifiable au statut " + statut + ".");
    }
}
