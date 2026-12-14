package fonea.ped.entity.exceptions;

/** Le contrat de travail demandé est introuvable. */
public class ContratIntrouvableException extends DomaineException {

    public ContratIntrouvableException(String idContrat) {
        super("Le contrat avec l'id " + idContrat + " est introuvable.");
    }
}

