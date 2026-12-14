package fonea.ped.entity.exceptions;

public class MiseEnStageIntrouvableException extends DomaineException {
    public MiseEnStageIntrouvableException(String idMiseStage) {
        super("La mise en stage avec l'id " + idMiseStage + " est introuvable.");
    }
}

