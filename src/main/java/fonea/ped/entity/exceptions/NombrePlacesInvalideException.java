package fonea.ped.entity.exceptions;

public class NombrePlacesInvalideException extends DomaineException {
    public NombrePlacesInvalideException() {
        super("Le nombre de places doit être strictement positif.");
    }
}

