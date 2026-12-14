package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.securite.Notification;
import fonea.ped.interfaceAdapter.gateways.*;

/**
 * Diffusion temps réel des notifications (RG-57).
 */
class SseDiffusionNotificationsTest {

    private final SseDiffusionNotifications diffusion = new SseDiffusionNotifications();

    private static Notification notification(String id, String idUtilisateur) {
        return new Notification(id, "OFFRE_PUBLIEE", "Nouvelle offre publiée", idUtilisateur);
    }

    @Test
    @DisplayName("Un abonnement est ouvert par utilisateur")
    void ouvreUnAbonnement() {
        assertThat(diffusion.abonner("USR-1")).isNotNull();
        assertThat(diffusion.nombreAbonnes("USR-1")).isEqualTo(1);
        assertThat(diffusion.nombreAbonnes("USR-2")).isZero();
    }

    @Test
    @DisplayName("Diffuser sans abonné ne fait rien")
    void diffuseSansAbonne() {
        diffusion.publier("USR-1", notification("NTF-1", "USR-1"));

        assertThat(diffusion.nombreAbonnes("USR-1")).isZero();
    }

    @Test
    @DisplayName("Diffuser vers un flux ouvert ne lève pas d'erreur")
    void diffuseVersUnFluxOuvert() {
        diffusion.abonner("USR-1");

        diffusion.publier("USR-1", notification("NTF-1", "USR-1"));

        assertThat(diffusion.nombreAbonnes("USR-1")).isEqualTo(1);
    }

    @Test
    @DisplayName("Un flux terminé est retiré des abonnements")
    void retireUnFluxTermine() {
        var flux = diffusion.abonner("USR-1");
        flux.complete();

        diffusion.publier("USR-1", notification("NTF-1", "USR-1"));

        assertThat(diffusion.nombreAbonnes("USR-1")).isZero();
    }

    @Test
    @DisplayName("L'utilisateur abonné est obligatoire")
    void exigeUnUtilisateur() {
        assertThatThrownBy(() -> diffusion.abonner(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}


