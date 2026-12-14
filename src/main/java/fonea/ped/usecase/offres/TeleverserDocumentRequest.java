package fonea.ped.usecase.offres;

/** Entrée du cas d'usage « téléverser une pièce justificative » (RG-23, RG-61). */
public class TeleverserDocumentRequest {

    private final String idOffre;
    private final String idDiplome;
    private final String idTypeDocument;
    private final String nomFichier;
    private final byte[] contenu;

    public TeleverserDocumentRequest(String idOffre, String idDiplome,
                                     String idTypeDocument,
                                     String nomFichier, byte[] contenu) {
        this.idOffre = idOffre;
        this.idDiplome = idDiplome;
        this.idTypeDocument = idTypeDocument;
        this.nomFichier = nomFichier;
        this.contenu = contenu;
    }

    public String getIdOffre() { return idOffre; }
    public String getIdDiplome() { return idDiplome; }
    public String getIdTypeDocument() { return idTypeDocument; }
    public String getNomFichier() { return nomFichier; }
    public byte[] getContenu() { return contenu; }
}

