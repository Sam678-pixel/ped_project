package fonea.ped.entity.exceptions;

public class ImageOffreIntrouvableException extends DomaineException {

    public ImageOffreIntrouvableException(String idImage) {
        super("L'image d'offre " + idImage + " est introuvable.");
    }
}

