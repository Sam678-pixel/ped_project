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

class StockageDocumentLocalTest {

    @TempDir
    Path dossier;

    @Test
    @DisplayName("Stocker et relire un PDF")
    void stockeEtRelitUnPdf() {
        StockageDocumentLocal stockage = new StockageDocumentLocal(dossier.toString());
        byte[] contenu = {'%', 'P', 'D', 'F', '-', '1', '.', '4'};

        String chemin = stockage.stocker("DIP-1", "DOC-1", "cv.pdf", contenu);

        assertThat(Path.of(chemin)).exists();
        assertThat(stockage.lire(chemin)).isEqualTo(contenu);
    }

    @Test
    @DisplayName("Refuser un fichier qui n'est ni PDF, ni JPEG, ni PNG")
    void refuseUnFormatInvalide() {
        StockageDocumentLocal stockage = new StockageDocumentLocal(dossier.toString());

        assertThatThrownBy(() -> stockage.stocker(
                "DIP-1", "DOC-2", "notes.txt", "texte".getBytes()))
                .isInstanceOf(DocumentInvalideException.class);
    }

    @Test
    @DisplayName("Refuser un document de plus de 5 Mo")
    void refuseUnDocumentTropVolumineux() {
        StockageDocumentLocal stockage = new StockageDocumentLocal(dossier.toString());
        byte[] contenu = new byte[StockageDocumentLocal.TAILLE_MAX_OCTETS + 1];
        contenu[0] = '%';
        contenu[1] = 'P';
        contenu[2] = 'D';
        contenu[3] = 'F';

        assertThatThrownBy(() -> stockage.stocker("DIP-1", "DOC-3", "cv.pdf", contenu))
                .isInstanceOf(DocumentInvalideException.class)
                .hasMessageContaining("5 Mo");
    }

    @Test
    @DisplayName("Supprimer un document stocké")
    void supprimeUnDocument() {
        StockageDocumentLocal stockage = new StockageDocumentLocal(dossier.toString());
        String chemin = stockage.stocker(
                "DIP-1", "DOC-4", "cv.pdf", new byte[]{'%', 'P', 'D', 'F'});

        stockage.supprimer(chemin);

        assertThat(Files.exists(Path.of(chemin))).isFalse();
    }
}


