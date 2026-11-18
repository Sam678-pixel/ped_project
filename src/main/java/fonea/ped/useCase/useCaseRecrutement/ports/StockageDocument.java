package fonea.ped.useCase.useCaseRecrutement.ports;

/**
 * Port de stockage des pièces justificatives d'une candidature (RG-23).
 *
 * <p>Le nom physique est dérivé des identifiants serveur, jamais du nom
 * fourni par le client. Le contenu doit être un PDF, un JPEG ou un PNG.</p>
 */
public interface StockageDocument {

    String stocker(String idDiplome, String idDocument, String nomFichier, byte[] contenu);

    byte[] lire(String chemin);

    void supprimer(String chemin);
}
