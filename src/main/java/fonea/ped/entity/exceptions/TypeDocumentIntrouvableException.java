package fonea.ped.entity.exceptions;

/** Type de document absent du référentiel. */
public class TypeDocumentIntrouvableException extends DomaineException {

    public TypeDocumentIntrouvableException(String idTypeDocument) {
        super("Le type de document " + idTypeDocument + " est introuvable.");
    }
}

