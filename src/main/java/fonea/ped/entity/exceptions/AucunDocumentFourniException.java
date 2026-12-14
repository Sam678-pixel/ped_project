package fonea.ped.entity.exceptions;

public class AucunDocumentFourniException extends DomaineException {

    public AucunDocumentFourniException() {
        super("Les documents de candidature sont obligatoires "
                + "(CV, CNI, diplôme, récépissé, photo).");
    }
}

