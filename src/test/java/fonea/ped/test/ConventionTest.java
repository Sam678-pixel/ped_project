package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import fonea.ped.entity.convention.model.*;

class ConventionTest {

    private static final MotifResiliation MOTIF =
            new MotifResiliation("MR1", "Fin de partenariat");

    private Convention creerConventionActive() {
        return new Convention("C1", LocalDate.now(), 1000.0, 2000.0,
                StatutConvention.ACTIVE, new TypeConvention("TYP_STAGE"), "E1",
                "storage/conventions/C1.pdf", "hash-1");
    }

    @Test
    @DisplayName("Creer une convention avec statut ACTIVE par defaut si null")
    void doitAvoirStatutActifSiNull() {
        Convention c = new Convention("C2", LocalDate.now(), 500.0, 1000.0,
                null, null, "E2", null, null);
        assertThat(c.getStatutConvention()).isEqualTo(StatutConvention.ACTIVE);
    }

    @Test
    @DisplayName("Activer une convention deja active est idempotent")
    void doitActiverConvention() {
        Convention c = creerConventionActive();
        c.activer();
        assertThat(c.getStatutConvention()).isEqualTo(StatutConvention.ACTIVE);
    }

    @Test
    @DisplayName("Ne pas activer une convention resiliee")
    void neDoitPasActiverConventionResiliee() {
        Convention c = creerConventionActive();
        c.resilier("R1", MOTIF, "AGENT1");
        assertThatThrownBy(c::activer)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("résiliée");
    }

    @Test
    @DisplayName("Changer de statut avec valeur non nulle")
    void doitChangerStatut() {
        Convention c = creerConventionActive();
        c.changerStatut(StatutConvention.RESILIEE);
        assertThat(c.getStatutConvention()).isEqualTo(StatutConvention.RESILIEE);
    }

    @Test
    @DisplayName("Ne pas changer de statut avec null")
    void neDoitPasChangerStatutNull() {
        Convention c = creerConventionActive();
        assertThatThrownBy(() -> c.changerStatut(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("estActive renvoie true uniquement pour ACTIVE")
    void estActiveDoitEtreCorrect() {
        Convention c1 = creerConventionActive();
        assertThat(c1.estActive()).isTrue();

        Convention c2 = new Convention("C8", LocalDate.now(), 500.0, 1000.0,
                StatutConvention.RESILIEE, null, "E8", null, null);
        assertThat(c2.estActive()).isFalse();
    }

    @Test
    @DisplayName("Resilier une convention active cree une resiliation avec motif et precision")
    void resilierConventionActive() {
        Convention c = creerConventionActive();
        Resiliation r = c.resilier("R2", MOTIF, "AGENT2", "Depart anticipe");
        assertThat(r).isNotNull();
        assertThat(r.getIdResiliation()).isEqualTo("R2");
        assertThat(r.getInitiateur()).isEqualTo("AGENT2");
        assertThat(r.getIdConvention()).isEqualTo("C1");
        assertThat(r.getMotifResiliation()).isEqualTo(MOTIF);
        assertThat(r.getPrecision()).isEqualTo("Depart anticipe");
        assertThat(r.getDateResiliation()).isEqualTo(LocalDate.now());
        assertThat(c.getStatutConvention()).isEqualTo(StatutConvention.RESILIEE);
    }

    @Test
    @DisplayName("Ne pas resilier une convention deja resiliee")
    void nePasResilierDejaResiliee() {
        Convention c = creerConventionActive();
        c.resilier("R3", MOTIF, "AGENT3");
        assertThatThrownBy(() -> c.resilier("R4", MOTIF, "AGENT4"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("déjà résiliée");
    }

    @Test
    @DisplayName("Ne pas resilier si le motif est null")
    void nePasResilierSansMotif() {
        Convention c = creerConventionActive();
        assertThatThrownBy(() -> c.resilier("R5", null, "AGENT5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("motif");
    }

    @Test
    @DisplayName("Ne pas resilier si initiateur est vide ou null")
    void nePasResilierSansInitiateur() {
        Convention c = creerConventionActive();
        assertThatThrownBy(() -> c.resilier("R7", MOTIF, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("initiateur");
        assertThatThrownBy(() -> c.resilier("R8", MOTIF, "   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("initiateur");
    }

    @Test
    @DisplayName("Getters doivent retourner les valeurs, PDF compris")
    void gettersDoiventFonctionner() {
        LocalDate date = LocalDate.of(2026, 10, 23);
        Convention c = new Convention("C9", date, 1500.0, 2500.0,
                StatutConvention.ACTIVE, new TypeConvention("TYP_STAGE"), "E9",
                "storage/conventions/C9.pdf", "hash-9");
        assertThat(c.getIdConvention()).isEqualTo("C9");
        assertThat(c.getDateEffet()).isEqualTo(date);
        assertThat(c.getTauxFonea()).isEqualTo(1500.0);
        assertThat(c.getTauxEntreprise()).isEqualTo(2500.0);
        assertThat(c.getStatutConvention()).isEqualTo(StatutConvention.ACTIVE);
        assertThat(c.getIdEntreprise()).isEqualTo("E9");
        assertThat(c.getCheminPdf()).isEqualTo("storage/conventions/C9.pdf");
        assertThat(c.getHashPdf()).isEqualTo("hash-9");
    }
}


