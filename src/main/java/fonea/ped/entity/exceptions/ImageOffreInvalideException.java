package fonea.ped.entity.exceptions;

/** Le contenu fourni n'est pas une image exploitable (RG-12). */
public class ImageOffreInvalideException extends DomaineException {

    public ImageOffreInvalideException(String message) {
        super(message);
    }
}

