package fonea.ped.domain.exceptions;

import fonea.ped.domain.Offres.StatutOffre;

/** Une offre ne peut être supprimée qu'à l'état Brouillon (RG-21). */
public class SuppressionOffreImpossibleException extends DomaineException {

    public SuppressionOffreImpossibleException(String idOffre, StatutOffre statut) {
        super("L'offre " + idOffre + " ne peut être supprimée qu'en Brouillon (statut actuel : "
                + statut + ").");
    }
}
