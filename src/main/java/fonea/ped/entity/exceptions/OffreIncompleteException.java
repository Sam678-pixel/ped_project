package fonea.ped.entity.exceptions;

/** Les champs obligatoires ne sont pas tous renseignés avant soumission (RG-10). */
public class OffreIncompleteException extends DomaineException {

    public OffreIncompleteException(String idOffre, String champ) {
        super("L'offre " + idOffre + " est incomplète : le champ " + champ
                + " est obligatoire avant soumission.");
    }
}

