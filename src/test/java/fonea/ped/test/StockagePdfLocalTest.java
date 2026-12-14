package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fonea.ped.usecase.StockagePdf;
import fonea.ped.usecase.*;
import fonea.ped.infrastructure.stockage.*;

class StockagePdfLocalTest {

    @TempDir
    Path dossier;

    @Test
    @DisplayName("Un PDF valide est ecrit et son empreinte SHA-256 est calculee")
    void stockeEtLitUnPdf() {
        StockagePdfLocal stockage = new StockagePdfLocal(dossier.toString());
        byte[] contenu = "%PDF-1.7\nsignature".getBytes(StandardCharsets.UTF_8);

        StockagePdf.FichierStocke fichier =
                stockage.stocker("CNV-1", "convention.pdf", contenu);

        assertThat(fichier.chemin()).endsWith("CNV-1.pdf");
        assertThat(Files.exists(Path.of(fichier.chemin()))).isTrue();
        assertThat(fichier.hash()).hasSize(64);
        assertThat(stockage.lire(fichier.chemin())).isEqualTo(contenu);
    }

    @Test
    @DisplayName("Un contenu vide ou non PDF est refuse")
    void refuseUnContenuInvalide() {
        StockagePdfLocal stockage = new StockagePdfLocal(dossier.toString());

        assertThatThrownBy(() -> stockage.stocker("CNV-1", "convention.pdf", new byte[0]))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PDF");

        assertThatThrownBy(() -> stockage.stocker("CNV-1", "convention.pdf",
                "texte".getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PDF");
    }

    @Test
    @DisplayName("Lire une convention sans PDF est signale")
    void refuseUneLectureSansChemin() {
        StockagePdfLocal stockage = new StockagePdfLocal(dossier.toString());

        assertThatThrownBy(() -> stockage.lire(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Aucun PDF");
    }
}


