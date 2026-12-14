package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import fonea.ped.entity.securite.*;

class CompteTest {

    private Compte creerCompte() {
        return new Compte("C1", "AGT_DEMO", "agent@fonea.bi", "hash", "ROL_AGENT_PRESELECTION");
    }

    @Test
    @DisplayName("Le login est obligatoire")
    void loginObligatoire() {
        assertThatThrownBy(() -> new Compte("C1", "AGT_DEMO", null, "hash", "ROL_ADMIN"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("login");
        assertThatThrownBy(() -> new Compte("C1", "AGT_DEMO", "  ", "hash", "ROL_ADMIN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Le mot de passe est obligatoire")
    void passwordObligatoire() {
        assertThatThrownBy(() -> new Compte("C1", "AGT_DEMO", "login", null, "ROL_ADMIN"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mot de passe");
        assertThatThrownBy(() -> new Compte("C1", "AGT_DEMO", "login", " ", "ROL_ADMIN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Le profil est obligatoire")
    void profilObligatoire() {
        assertThatThrownBy(() -> new Compte("C1", "AGT_DEMO", "login", "hash", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("profil");
        assertThatThrownBy(() -> new Compte("C1", "AGT_DEMO", "login", "hash", "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Getters du compte")
    void getters() {
        Compte compte = creerCompte();
        assertThat(compte.getIdCompte()).isEqualTo("C1");
        assertThat(compte.getIdAgent()).isEqualTo("AGT_DEMO");
        assertThat(compte.getLogin()).isEqualTo("agent@fonea.bi");
        assertThat(compte.getPassword()).isEqualTo("hash");
        assertThat(compte.getProfil()).isEqualTo("ROL_AGENT_PRESELECTION");
    }

    @Test
    @DisplayName("Changer le mot de passe et le profil")
    void changerMotDePasseEtProfil() {
        Compte compte = creerCompte();
        compte.changerMotDePasse("nouveauHash");
        compte.changerProfil("ROL_ADMIN");
        assertThat(compte.getPassword()).isEqualTo("nouveauHash");
        assertThat(compte.getProfil()).isEqualTo("ROL_ADMIN");
    }

    @Test
    @DisplayName("Refuser un mot de passe ou un profil vide")
    void refuserValeursVides() {
        Compte compte = creerCompte();
        assertThatThrownBy(() -> compte.changerMotDePasse("  "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> compte.changerProfil(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Egalite basee sur l'identifiant et toString sans mot de passe")
    void egaliteEtToString() {
        assertThat(new Compte("C1", "AGT_A", "a@fonea.bi", "hash", "ROL_ADMIN"))
                .isEqualTo(new Compte("C1", "AGT_B", "b@fonea.bi", "autre", "ROL_DG"));
        assertThat(new Compte("C1", "AGT_A", "a@fonea.bi", "hash", "ROL_ADMIN"))
                .isNotEqualTo(new Compte("C2", "AGT_A", "a@fonea.bi", "hash", "ROL_ADMIN"));
        assertThat(creerCompte().toString()).doesNotContain("hash");
    }
}


