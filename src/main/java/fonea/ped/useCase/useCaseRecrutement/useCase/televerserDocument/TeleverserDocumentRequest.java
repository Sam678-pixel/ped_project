package fonea.ped.useCase.useCaseRecrutement.useCase.televerserDocument;

/** Entrée du cas d'usage « téléverser une pièce justificative » (RG-23). */
public class TeleverserDocumentRequest {

    private final String idDiplome;
    private final String idTypeDocument;
    private final String nomFichier;
    private final byte[] contenu;

    public TeleverserDocumentRequest(String idDiplome, String idTypeDocument,
                                     String nomFichier, byte[] contenu) {
        this.idDiplome = idDiplome;
        this.idTypeDocument = idTypeDocument;
        this.nomFichier = nomFichier;
        this.contenu = contenu;
    }

    public String getIdDiplome() { return idDiplome; }
    public String getIdTypeDocument() { return idTypeDocument; }
    public String getNomFichier() { return nomFichier; }
    public byte[] getContenu() { return contenu; }
}
