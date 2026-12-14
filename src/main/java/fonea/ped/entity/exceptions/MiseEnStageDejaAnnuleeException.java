package fonea.ped.entity.exceptions;

/**
 * Une mise en stage annulée ne peut pas l'être une seconde fois (RG-28).
 */
public class MiseEnStageDejaAnnuleeException extends DomaineException {

    public MiseEnStageDejaAnnuleeException(String idMiseStage) {
        super("La mise en stage " + idMiseStage + " est déjà annulée.");
    }
}

