package fonea.ped.entity.exceptions;

/**
 * Un diplômé ne peut avoir qu'une seule mise en stage active (RG-44, RG-48).
 */
public class DiplomeDejaEnStageException extends DomaineException {

    public DiplomeDejaEnStageException(String idDiplome) {
        super("Le diplômé " + idDiplome + " a déjà une mise en stage active.");
    }
}

