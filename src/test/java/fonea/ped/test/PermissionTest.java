package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import fonea.ped.entity.securite.*;

class PermissionTest {

    @Test
    @DisplayName("Le code de la permission est obligatoire")
    void codeObligatoire() {
        assertThatThrownBy(() -> new Permission("P1", null, "Créer une offre"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("code");
    }

    @Test
    @DisplayName("Getters de la permission")
    void getters() {
        Permission p = new Permission("P1", "OFFRE_CREATE", "Créer une offre");
        assertThat(p.getIdPermission()).isEqualTo("P1");
        assertThat(p.getCodePermission()).isEqualTo("OFFRE_CREATE");
        assertThat(p.getDescription()).isEqualTo("Créer une offre");
    }

    @Test
    @DisplayName("Egalite basee sur l'identifiant")
    void egaliteParId() {
        assertThat(new Permission("P1", "A", "x")).isEqualTo(new Permission("P1", "B", "y"));
        assertThat(new Permission("P1", "A", "x")).isNotEqualTo(new Permission("P2", "A", "x"));
    }

    @Test
    @DisplayName("Une permission est active par defaut")
    void activeParDefaut() {
        assertThat(new Permission("P1", "A", "x").isActif()).isTrue();
        assertThat(new Permission("P1", "A", "x", false).isActif()).isFalse();
    }

    @Test
    @DisplayName("Desactiver puis reactiver une permission")
    void desactiverEtReactiver() {
        Permission p = new Permission("P1", "A", "x");
        p.desactiver();
        assertThat(p.isActif()).isFalse();
        p.activer();
        assertThat(p.isActif()).isTrue();
    }

    @Test
    @DisplayName("Modifier les metadonnees d'une permission")
    void modifierMetadonnees() {
        Permission p = new Permission("P1", "A", "x");
        p.modifier("B", "Nouvelle description");
        assertThat(p.getCodePermission()).isEqualTo("B");
        assertThat(p.getDescription()).isEqualTo("Nouvelle description");
        assertThatThrownBy(() -> p.modifier("  ", "y"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("code");
    }
}


