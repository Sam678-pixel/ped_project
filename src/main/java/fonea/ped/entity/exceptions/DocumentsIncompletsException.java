package fonea.ped.entity.exceptions;

public class DocumentsIncompletsException extends DomaineException {

    public DocumentsIncompletsException() {
        super("Les documents fournis sont incomplets : CV, CNI, diplôme, "
                + "récépissé et photo sont obligatoires.");
    }
}

