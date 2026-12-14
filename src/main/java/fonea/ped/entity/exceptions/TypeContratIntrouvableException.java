package fonea.ped.entity.exceptions;

public class TypeContratIntrouvableException extends DomaineException {
    public TypeContratIntrouvableException(String idTypeContrat) {
        super("Le type de contrat avec l'id " + idTypeContrat + " est introuvable.");
    }
}

