package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fonea.ped.entity.exceptions.DocumentInvalideException;
import fonea.ped.infrastructure.stockage.*;

class StockageOffresLocalTest {

    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '4'};

    @TempDir
    Path racine;

    private StockageOffresLocal stockage() {
        return new StockageOffresLocal(racine.toString());
    }

    @Test
    @DisplayName("Le répertoire d'une offre est normalisé : {intitule}_{idOffre}")
    void creeUnRepertoireNormalise() {
        String chemin = stockage().creerRepertoireOffre("Développeur Java", "OFF-1");

        assertThat(Path.of(chemin)).isDirectory();
        assertThat(Path.of(chemin).getFileName().toString())
                .isEqualTo("developpeur_java_OFF-1");
    }

    @Test
    @DisplayName("Une pièce est stockée dans le dossier provisoire puis relue")
    void stockeEtRelitUnePiece() {
        StockageOffresLocal stockage = stockage();
        stockage.creerRepertoireOffre("Développeur Java", "OFF-1");
        String dossier = stockage.cheminDossierCandidatProvisoire(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1");

        assertThat(Path.of(dossier).getFileName().toString())
                .isEqualTo("habimana_bienaime_DIP-1");

        String fichier = stockage.stockerDocument(dossier, "DOC-1", "cv.pdf", PDF);

        assertThat(Path.of(fichier)).exists();
        assertThat(stockage.lire(fichier)).isEqualTo(PDF);
    }

    @Test
    @DisplayName("Le dossier provisoire devient {nom}_{prenom} au dépôt")
    void finaliseLeDossierCandidature() {
        StockageOffresLocal stockage = stockage();
        stockage.creerRepertoireOffre("Développeur Java", "OFF-1");
        String provisoire = stockage.cheminDossierCandidatProvisoire(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1");
        String fichier = stockage.stockerDocument(provisoire, "DOC-1", "cv.pdf", PDF);

        String dossier = stockage.finaliserDossierCandidature(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1", "CND-1");

        assertThat(Path.of(dossier).getFileName().toString())
                .isEqualTo("habimana_bienaime");
        assertThat(Path.of(dossier)).isDirectory();
        assertThat(Path.of(dossier).resolve("DOC-1.pdf")).exists();
        assertThat(Path.of(provisoire)).doesNotExist();
        assertThat(fichier).endsWith("DOC-1.pdf");
    }

    @Test
    @DisplayName("Un homonyme est suffixé par l'identifiant de candidature")
    void suffixeLeDossierDUnHomonyme() {
        StockageOffresLocal stockage = stockage();
        stockage.creerRepertoireOffre("Développeur Java", "OFF-1");
        stockage.finaliserDossierCandidature(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1", "CND-1");

        String provisoire = stockage.cheminDossierCandidatProvisoire(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-2");
        stockage.stockerDocument(provisoire, "DOC-2", "cv.pdf", PDF);

        String dossier = stockage.finaliserDossierCandidature(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-2", "CND-2");

        assertThat(Path.of(dossier).getFileName().toString())
                .isEqualTo("habimana_bienaime_CND-2");
        assertThat(Path.of(dossier).resolve("DOC-2.pdf")).exists();
    }

    @Test
    @DisplayName("Une reprise réutilise le dossier final déjà créé")
    void reutiliseLeDossierFinalEnCasDeReprise() {
        StockageOffresLocal stockage = stockage();
        stockage.creerRepertoireOffre("Développeur Java", "OFF-1");
        String premier = stockage.finaliserDossierCandidature(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1", "CND-1");

        String second = stockage.finaliserDossierCandidature(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1", "CND-1");

        assertThat(second).isEqualTo(premier);
        assertThat(Path.of(second).getFileName().toString())
                .isEqualTo("habimana_bienaime");
    }

    @Test
    @DisplayName("Renommer une offre déplace aussi les dossiers de candidature")
    void renommeLeRepertoireAvecSonContenu() {
        StockageOffresLocal stockage = stockage();
        stockage.creerRepertoireOffre("Développeur Java", "OFF-1");
        String dossier = stockage.cheminDossierCandidatProvisoire(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1");
        stockage.stockerDocument(dossier, "DOC-1", "cv.pdf", PDF);

        String nouveau = stockage.renommerRepertoireOffre(
                "Développeur Java", "Développeur confirmé", "OFF-1");

        assertThat(Path.of(nouveau).getFileName().toString())
                .isEqualTo("developpeur_confirme_OFF-1");
        assertThat(Path.of(nouveau).resolve("habimana_bienaime_DIP-1"))
                .isDirectory();
        assertThat(Path.of(nouveau)
                .resolve("habimana_bienaime_DIP-1").resolve("DOC-1.pdf")).exists();
    }

    @Test
    @DisplayName("Supprimer une offre supprime tout son contenu")
    void supprimeLeRepertoireEtSonContenu() {
        StockageOffresLocal stockage = stockage();
        String chemin = stockage.creerRepertoireOffre("Développeur Java", "OFF-1");
        stockage.stockerDocument(
                Path.of(chemin).resolve("habimana_bienaime").toString(),
                "DOC-1", "cv.pdf", PDF);

        stockage.supprimerRepertoireOffre("Développeur Java", "OFF-1");

        assertThat(Path.of(chemin)).doesNotExist();
    }

    @Test
    @DisplayName("Un fichier qui n'est ni PDF, ni JPEG, ni PNG est refusé")
    void refuseUnFormatInvalide() {
        StockageOffresLocal stockage = stockage();
        String dossier = stockage.cheminDossierCandidatProvisoire(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1");

        assertThatThrownBy(() -> stockage.stockerDocument(
                dossier, "DOC-1", "notes.txt", "texte".getBytes()))
                .isInstanceOf(DocumentInvalideException.class);
    }

    @Test
    @DisplayName("Un document de plus de 5 Mo est refusé")
    void refuseUnDocumentTropVolumineux() {
        StockageOffresLocal stockage = stockage();
        String dossier = stockage.cheminDossierCandidatProvisoire(
                "Développeur Java", "OFF-1", "HABIMANA", "Bienaimé", "DIP-1");
        byte[] contenu = new byte[StockageOffresLocal.TAILLE_MAX_OCTETS + 1];
        contenu[0] = '%';
        contenu[1] = 'P';
        contenu[2] = 'D';
        contenu[3] = 'F';

        assertThatThrownBy(() -> stockage.stockerDocument(
                dossier, "DOC-1", "cv.pdf", contenu))
                .isInstanceOf(DocumentInvalideException.class)
                .hasMessageContaining("5 Mo");
    }

    @Test
    @DisplayName("Un identifiant d'offre vide est refusé")
    void refuseUnIdentifiantVide() {
        assertThatThrownBy(() -> stockage().creerRepertoireOffre("Stage", "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Un identifiant contenant des séparateurs reste sous la racine")
    void neutraliseUnIdentifiantDangereux() {
        String chemin = stockage().creerRepertoireOffre("Stage", "../../evasion");

        Path normalise = Path.of(chemin).toAbsolutePath().normalize();
        assertThat(normalise.startsWith(racine.toAbsolutePath().normalize())).isTrue();
        assertThat(normalise.getFileName().toString()).doesNotContain("/", "\\", "..");
    }
}


