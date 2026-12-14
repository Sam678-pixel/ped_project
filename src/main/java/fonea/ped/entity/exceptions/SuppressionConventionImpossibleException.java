package fonea.ped.entity.exceptions;

/** Une convention à laquelle des offres sont rattachées ne peut pas être supprimée (RG-08). */
public class SuppressionConventionImpossibleException extends DomaineException {

    public SuppressionConventionImpossibleException(String idConvention, int nombreOffres) {
        super("La convention " + idConvention + " ne peut pas être supprimée : "
                + nombreOffres + " offre(s) y sont rattachées.");
    }
}

