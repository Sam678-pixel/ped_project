package fonea.ped.entity.exceptions;

/** La version fournie par le client ne correspond plus à celle stockée (RG-19/RG-20). */
public class ConflitVersionException extends DomaineException {

    public ConflitVersionException(String idOffre, int versionFournie, int versionActuelle) {
        super("Conflit de version sur l'offre " + idOffre + " : version fournie "
                + versionFournie + ", version actuelle " + versionActuelle + ".");
    }
}

