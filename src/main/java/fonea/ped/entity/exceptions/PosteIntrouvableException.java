package fonea.ped.entity.exceptions;

public class PosteIntrouvableException extends DomaineException {
    public PosteIntrouvableException(String idPoste) {
        super("Le poste avec l'id " + idPoste + " est introuvable.");
    }
}

