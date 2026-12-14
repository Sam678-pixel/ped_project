package fonea.ped.entity.exceptions;

/** Une offre ne peut porter que cinq images (RG-12). */
public class ImagesOffreLimiteException extends DomaineException {

    public ImagesOffreLimiteException(String idOffre) {
        super("L'offre " + idOffre + " possède déjà le maximum de 5 images.");
    }
}

