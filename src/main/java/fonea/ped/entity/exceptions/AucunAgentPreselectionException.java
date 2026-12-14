package fonea.ped.entity.exceptions;

/** Aucun agent de présélection n'est disponible pour une répartition (RG-31). */
public class AucunAgentPreselectionException extends DomaineException {

    public AucunAgentPreselectionException() {
        super("Aucun agent de présélection n'est disponible pour cette répartition.");
    }
}

