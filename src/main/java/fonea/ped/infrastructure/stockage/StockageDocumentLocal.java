package fonea.ped.infrastructure.stockage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fonea.ped.domain.exceptions.DocumentInvalideException;
import fonea.ped.useCase.useCaseRecrutement.ports.StockageDocument;

/**
 * Stockage local des pièces justificatives de candidature (RG-23).
 *
 * <p>Le dossier est configurable par {@code ped.candidature.document-dir}.
 * Le nom physique est dérivé des identifiants serveur, jamais du nom fourni
 * par le client. Le format est déduit de la signature binaire : PDF, JPEG ou
 * PNG. La taille maximale est de 5 Mo par pièce.</p>
 */
@Component
public class StockageDocumentLocal implements StockageDocument {

    static final int TAILLE_MAX_OCTETS = 5 * 1024 * 1024;

    private static final byte[] SIGNATURE_PDF = {'%', 'P', 'D', 'F'};
    private static final byte[] SIGNATURE_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] SIGNATURE_PNG = {
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private final Path dossier;

    public StockageDocumentLocal(
            @Value("${ped.candidature.document-dir:storage/candidatures}") String dossier) {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    @Override
    public String stocker(String idDiplome, String idDocument,
                          String nomFichier, byte[] contenu) {
        if (idDiplome == null || idDiplome.isBlank()
                || idDocument == null || idDocument.isBlank()) {
            throw new DocumentInvalideException(
                    "Les identifiants du diplômé et du document sont obligatoires.");
        }
        if (contenu == null || contenu.length == 0) {
            throw new DocumentInvalideException("Le document est obligatoire.");
        }
        if (contenu.length > TAILLE_MAX_OCTETS) {
            throw new DocumentInvalideException(
                    "Le document dépasse la taille maximale de 5 Mo.");
        }

        String extension = extensionDe(contenu);
        if (extension == null) {
            throw new DocumentInvalideException(
                    "Le document doit être un PDF, un JPEG ou un PNG.");
        }

        try {
            Path repertoire = dossier.resolve(idDiplome).normalize();
            if (!repertoire.startsWith(dossier)) {
                throw new DocumentInvalideException("Identifiant de diplômé invalide.");
            }
            Files.createDirectories(repertoire);
            Path cible = repertoire.resolve(idDocument + "." + extension).normalize();
            if (!cible.startsWith(repertoire)) {
                throw new DocumentInvalideException("Identifiant de document invalide.");
            }
            Files.write(cible, contenu);
            return cible.toString();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible d'enregistrer le document de candidature.", e);
        }
    }

    @Override
    public byte[] lire(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalStateException("Aucun document n'est associé à cette candidature.");
        }
        try {
            return Files.readAllBytes(Path.of(chemin));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de lire le document de candidature.", e);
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
            throw new IllegalStateException(
                    "Impossible de supprimer le document de candidature.", e);
        }
    }

    private static String extensionDe(byte[] contenu) {
        if (commencePar(contenu, SIGNATURE_PDF)) {
            return "pdf";
        }
        if (commencePar(contenu, SIGNATURE_JPEG)) {
            return "jpg";
        }
        if (commencePar(contenu, SIGNATURE_PNG)) {
            return "png";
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
}
