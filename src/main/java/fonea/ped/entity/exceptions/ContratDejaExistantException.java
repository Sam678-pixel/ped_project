package fonea.ped.entity.exceptions;

/** Une insertion ne peut porter qu'un seul contrat de travail (RG-50). */
public class ContratDejaExistantException extends DomaineException {

    public ContratDejaExistantException(String idInsertion) {
        super("Un contrat existe déjà pour l'insertion " + idInsertion + ".");
    }
}

