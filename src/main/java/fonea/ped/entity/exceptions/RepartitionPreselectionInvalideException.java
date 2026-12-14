package fonea.ped.entity.exceptions;

/** Répartition des lots incohérente (agent inconnu, candidature hors offre, doublon…). */
public class RepartitionPreselectionInvalideException extends DomaineException {

    public RepartitionPreselectionInvalideException(String message) {
        super(message);
    }
}

