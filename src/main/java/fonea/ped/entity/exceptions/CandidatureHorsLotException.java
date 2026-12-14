package fonea.ped.entity.exceptions;

/** Une candidature n'appartient à aucun lot, ou à un lot d'un autre agent (RG-31, RG-33). */
public class CandidatureHorsLotException extends DomaineException {

    public CandidatureHorsLotException(String idCandidature) {
        super("La candidature " + idCandidature
                + " n'est affectée à aucun lot de présélection.");
    }

    public CandidatureHorsLotException(String idCandidature, String idAgent) {
        super("La candidature " + idCandidature
                + " n'appartient pas à un lot de l'agent " + idAgent + ".");
    }
}

