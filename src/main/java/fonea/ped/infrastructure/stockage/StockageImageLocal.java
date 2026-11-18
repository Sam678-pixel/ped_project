package fonea.ped.infrastructure.stockage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fonea.ped.domain.exceptions.ImageOffreInvalideException;
import fonea.ped.useCase.useCaseOffres.ports.StockageImage;

/**
 * Stockage local des images d'une offre (RG-12).
 *
 * <p>Le nom physique est dérivé des identifiants serveur, jamais du nom
 * fourni par le client. Le type est déduit de la signature binaire, ce qui
 * empêche de stocker un fichier arbitraire sous une extension d'image.</p>
 */
@Component
public class StockageImageLocal implements StockageImage {

    private static final byte[] SIGNATURE_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] SIGNATURE_PNG = {
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] SIGNATURE_GIF = {'G', 'I', 'F', '8'};

    private final Path dossier;

    public StockageImageLocal(
            @Value("${ped.offre.image-dir:storage/offres}") String dossier) {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    @Override
    public String stocker(String idOffre, String idImage, String nomFichier, byte[] contenu) {
        if (idOffre == null || idOffre.isBlank() || idImage == null || idImage.isBlank()) {
            throw new ImageOffreInvalideException("Identifiants d'offre ou d'image manquants.");
        }
        if (contenu == null || contenu.length == 0) {
            throw new ImageOffreInvalideException("L'image est obligatoire.");
        }

        String extension = extensionDe(contenu);
        if (extension == null) {
            throw new ImageOffreInvalideException(
                    "Le fichier fourni n'est pas une image JPEG, PNG, GIF ou WEBP.");
        }

        try {
            Path repertoire = dossier.resolve(idOffre).normalize();
            if (!repertoire.startsWith(dossier)) {
                throw new ImageOffreInvalideException("Identifiant d'offre invalide.");
            }
            Files.createDirectories(repertoire);
            Path cible = repertoire.resolve(idImage + "." + extension).normalize();
            if (!cible.startsWith(repertoire)) {
                throw new ImageOffreInvalideException("Identifiant d'image invalide.");
            }
            Files.write(cible, contenu);
            return cible.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer l'image de l'offre.", e);
        }
    }

    @Override
    public byte[] lire(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalStateException("Aucune image n'est associée à cette offre.");
        }
        try {
            return Files.readAllBytes(Path.of(chemin));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire l'image de l'offre.", e);
        }
    }

    @Override
    public void supprimer(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(chemin));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de supprimer l'image de l'offre.", e);
        }
    }

    private static String extensionDe(byte[] contenu) {
        if (commencePar(contenu, SIGNATURE_JPEG)) {
            return "jpg";
        }
        if (commencePar(contenu, SIGNATURE_PNG)) {
            return "png";
        }
        if (commencePar(contenu, SIGNATURE_GIF)) {
            return "gif";
        }
        if (contenu.length >= 12
                && contenu[0] == 'R' && contenu[1] == 'I' && contenu[2] == 'F' && contenu[3] == 'F'
                && contenu[8] == 'W' && contenu[9] == 'E' && contenu[10] == 'B' && contenu[11] == 'P') {
            return "webp";
        }
        return null;
    }

    private static boolean commencePar(byte[] contenu, byte[] signature) {
        if (contenu.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (contenu[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    /** Utilisé uniquement pour valider l'extension annoncée par le client. */
    static boolean extensionAcceptee(String nomFichier) {
        if (nomFichier == null || nomFichier.isBlank()) {
            return true;
        }
        String nom = nomFichier.toLowerCase(Locale.ROOT);
        return nom.endsWith(".jpg") || nom.endsWith(".jpeg") || nom.endsWith(".png")
                || nom.endsWith(".gif") || nom.endsWith(".webp");
    }
}
