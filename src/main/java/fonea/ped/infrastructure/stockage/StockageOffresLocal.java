package fonea.ped.infrastructure.stockage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fonea.ped.entity.exceptions.DocumentInvalideException;
import fonea.ped.usecase.StockageOffres;

/**
 * Stockage local des dossiers d'offres et de candidatures (RG-59 à RG-71).
 *
 * <p>La racine est configurable par {@code ped.stockage.offres-dir}. Les noms
 * de dossiers sont normalisés : minuscules, sans accents, les caractères non
 * alphanumériques remplacés par {@code _}. Le nom physique d'une pièce est
 * dérivé de l'identifiant serveur, jamais du nom fourni par le client.</p>
 */
@Component
public class StockageOffresLocal implements StockageOffres {

    public static final int TAILLE_MAX_OCTETS = 5 * 1024 * 1024;

    private static final byte[] SIGNATURE_PDF = {'%', 'P', 'D', 'F'};
    private static final byte[] SIGNATURE_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] SIGNATURE_PNG = {
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private final Path racine;

    public StockageOffresLocal(
            @Value("${ped.stockage.offres-dir:storage/offres}") String racine) {
        this.racine = Path.of(racine).toAbsolutePath().normalize();
    }

    @Override
    public String creerRepertoireOffre(String intitule, String idOffre) {
        Path repertoire = repertoireOffre(intitule, idOffre);
        try {
            Files.createDirectories(repertoire);
            return repertoire.toString();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de créer le répertoire de l'offre " + idOffre + ".", e);
        }
    }

    @Override
    public String cheminRepertoireOffre(String intitule, String idOffre) {
        return repertoireOffre(intitule, idOffre).toString();
    }

    @Override
    public String renommerRepertoireOffre(String ancienIntitule, String nouvelIntitule,
                                          String idOffre) {
        Path ancien = repertoireOffre(ancienIntitule, idOffre);
        Path nouveau = repertoireOffre(nouvelIntitule, idOffre);
        if (ancien.equals(nouveau)) {
            return nouveau.toString();
        }
        try {
            if (Files.isDirectory(ancien)) {
                if (Files.exists(nouveau)) {
                    throw new IllegalStateException(
                            "Le répertoire " + nouveau.getFileName()
                                    + " existe déjà pour l'offre " + idOffre + ".");
                }
                Files.createDirectories(nouveau.getParent());
                Files.move(ancien, nouveau);
            } else {
                Files.createDirectories(nouveau);
            }
            return nouveau.toString();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de renommer le répertoire de l'offre " + idOffre + ".", e);
        }
    }

    @Override
    public void supprimerRepertoireOffre(String intitule, String idOffre) {
        try {
            supprimerRecursivement(repertoireOffre(intitule, idOffre));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de supprimer le répertoire de l'offre " + idOffre + ".", e);
        }
    }

    @Override
    public String cheminDossierCandidatProvisoire(String intituleOffre, String idOffre,
                                                  String nom, String prenom, String idDiplome) {
        Path offre = repertoireOffre(intituleOffre, idOffre);
        return resoudre(offre, nomDossierProvisoire(nom, prenom, idDiplome)).toString();
    }

    @Override
    public String finaliserDossierCandidature(String intituleOffre, String idOffre,
                                              String nom, String prenom,
                                              String idDiplome, String idCandidature) {
        Path offre = repertoireOffre(intituleOffre, idOffre);
        Path provisoire = resoudre(offre, nomDossierProvisoire(nom, prenom, idDiplome));
        Path base = resoudre(offre, nomDossierCandidat(nom, prenom));
        boolean provisoireExiste = Files.isDirectory(provisoire);
        // Homonyme : le dossier de base est déjà pris par un autre candidat.
        // Reprise : le provisoire a déjà été déplacé, on réutilise alors le base.
        Path cible = provisoireExiste && Files.exists(base)
                ? resoudre(offre,
                        nomDossierCandidat(nom, prenom) + "_" + identifiant(idCandidature))
                : base;
        try {
            Files.createDirectories(offre);
            if (provisoireExiste) {
                if (Files.exists(cible)) {
                    throw new IllegalStateException(
                            "Le dossier de candidature " + cible.getFileName()
                                    + " existe déjà dans l'offre " + idOffre + ".");
                }
                Files.move(provisoire, cible);
            } else {
                Files.createDirectories(cible);
            }
            return cible.toString();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de préparer le dossier de candidature pour l'offre "
                            + idOffre + ".", e);
        }
    }

    @Override
    public String stockerDocument(String cheminDossier, String idDocument,
                                  String nomFichier, byte[] contenu) {
        if (idDocument == null || idDocument.isBlank()) {
            throw new DocumentInvalideException("L'identifiant du document est obligatoire.");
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

        Path repertoire = Path.of(cheminDossier).toAbsolutePath().normalize();
        if (!repertoire.startsWith(racine)) {
            throw new DocumentInvalideException("Dossier de candidature invalide.");
        }
        try {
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
    public boolean existe(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            return false;
        }
        return Files.isDirectory(Path.of(chemin));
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
    public void supprimerFichier(String chemin) {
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

    // ==================== Chemins ====================

    private Path repertoireOffre(String intitule, String idOffre) {
        return resoudre(racine, nomRepertoireOffre(intitule, idOffre));
    }

    private static String nomRepertoireOffre(String intitule, String idOffre) {
        return normaliser(intitule, "offre") + "_" + identifiant(idOffre);
    }

    private static String nomDossierCandidat(String nom, String prenom) {
        return normaliser(nom, "candidat") + "_" + normaliser(prenom, "candidat");
    }

    private static String nomDossierProvisoire(String nom, String prenom, String idDiplome) {
        return nomDossierCandidat(nom, prenom) + "_" + identifiant(idDiplome);
    }

    private Path resoudre(Path parent, String nom) {
        Path resolu = parent.resolve(nom).normalize();
        if (!resolu.startsWith(parent)) {
            throw new IllegalArgumentException("Nom de dossier invalide.");
        }
        return resolu;
    }

    /** Normalise un libellé : minuscules, sans accents, séparateurs uniques. */
    static String normaliser(String valeur, String defaut) {
        if (valeur == null) {
            return defaut;
        }
        String resultat = Normalizer.normalize(valeur, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return resultat.isEmpty() ? defaut : resultat;
    }

    /** Nettoie un identifiant pour qu'il forme un seul segment de chemin sûr. */
    static String identifiant(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Identifiant obligatoire.");
        }
        String nettoye = valeur.trim().replaceAll("[^A-Za-z0-9_-]", "_");
        if (nettoye.isEmpty() || ".".equals(nettoye) || "..".equals(nettoye)) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }
        return nettoye;
    }

    private static void supprimerRecursivement(Path racine) throws IOException {
        if (!Files.exists(racine)) {
            return;
        }
        try (Stream<Path> chemins = Files.walk(racine)) {
            for (Path chemin : chemins.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(chemin);
            }
        }
    }

    // ==================== Validation binaire ====================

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

