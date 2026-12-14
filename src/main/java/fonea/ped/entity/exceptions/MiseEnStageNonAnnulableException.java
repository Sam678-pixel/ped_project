package fonea.ped.entity.exceptions;

/**
 * Une mise en stage terminée par un décrochage ne peut pas être annulée.
 */
public class MiseEnStageNonAnnulableException extends DomaineException {

    public MiseEnStageNonAnnulableException(String idMiseStage, String raison) {
        super("La mise en stage " + idMiseStage + " n'est pas annulable : " + raison);
    }
}

