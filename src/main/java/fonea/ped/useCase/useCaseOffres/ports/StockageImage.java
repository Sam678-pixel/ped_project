package fonea.ped.useCase.useCaseOffres.ports;

/**
 * Port de stockage des images de la galerie d'une offre (RG-12).
 *
 * <p>Le nom physique est dérivé des identifiants serveur, jamais du nom
 * fourni par le client. Le contenu doit être une image reconnaissable.</p>
 */
public interface StockageImage {

    String stocker(String idOffre, String idImage, String nomFichier, byte[] contenu);

    byte[] lire(String chemin);

    void supprimer(String chemin);
}
