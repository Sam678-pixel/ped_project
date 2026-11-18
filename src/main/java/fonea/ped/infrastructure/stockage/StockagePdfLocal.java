package fonea.ped.infrastructure.stockage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fonea.ped.useCase.UseCaseConvention.ports.StockagePdf;

/**
 * Stockage local des PDF de convention.
 *
 * <p>Le dossier est configurable par {@code ped.convention.pdf-dir}. Le nom
 * physique est dérivé de l'identifiant de la convention, jamais du nom fourni
 * par le client. Le contenu doit commencer par la signature PDF et une
 * empreinte SHA-256 est calculée pour permettre un contrôle d'intégrité.</p>
 */
@Component
public class StockagePdfLocal implements StockagePdf {

    private static final byte[] SIGNATURE_PDF = {'%', 'P', 'D', 'F'};

    private final Path dossier;

    public StockagePdfLocal(
            @Value("${ped.convention.pdf-dir:storage/conventions}") String dossier) {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    @Override
    public FichierStocke stocker(String idConvention, String nomFichier, byte[] contenu) {
        if (idConvention == null || idConvention.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de la convention est obligatoire.");
        }
        if (contenu == null || contenu.length == 0) {
            throw new IllegalArgumentException("Le PDF de la convention est obligatoire.");
        }
        if (!commenceParSignaturePdf(contenu)) {
            throw new IllegalArgumentException("Le fichier fourni n'est pas un PDF.");
        }
        if (nomFichier != null && !nomFichier.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Le nom du fichier doit se terminer par .pdf.");
        }

        try {
            Files.createDirectories(dossier);
            Path cible = dossier.resolve(idConvention + ".pdf").normalize();
            if (!cible.startsWith(dossier)) {
                throw new IllegalArgumentException("Identifiant de convention invalide.");
            }
            Files.write(cible, contenu);
            return new FichierStocke(cible.toString(), sha256(contenu));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer le PDF de la convention.", e);
        }
    }

    @Override
    public byte[] lire(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalStateException("Aucun PDF n'est associé à cette convention.");
        }
        try {
            return Files.readAllBytes(Path.of(chemin));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le PDF de la convention.", e);
        }
    }

    private static boolean commenceParSignaturePdf(byte[] contenu) {
        if (contenu.length < SIGNATURE_PDF.length) {
            return false;
        }
        for (int i = 0; i < SIGNATURE_PDF.length; i++) {
            if (contenu[i] != SIGNATURE_PDF[i]) {
                return false;
            }
        }
        return true;
    }

    private static String sha256(byte[] contenu) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(contenu));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible.", e);
        }
    }
}
