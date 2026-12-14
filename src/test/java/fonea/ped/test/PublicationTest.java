package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import fonea.ped.entity.Offres.*;

class PublicationTest {

    private Publication creerPublication(LocalDate expiration) {
        return new Publication("PUB1", LocalDate.now().minusDays(2), expiration, "AG1", "O1");
    }

    @Test
    @DisplayName("Une publication sans date d'expiration n'est pas active")
    void pasActiveSansDateExpiration() {
        assertThat(creerPublication(null).estActive()).isFalse();
    }

    @Test
    @DisplayName("Une publication dont l'expiration est future est active")
    void activeSiExpirationFuture() {
        assertThat(creerPublication(LocalDate.now().plusDays(5)).estActive()).isTrue();
    }

    @Test
    @DisplayName("Une publication dont l'expiration est passee n'est pas active")
    void inactiveSiExpirationPassee() {
        assertThat(creerPublication(LocalDate.now().minusDays(1)).estActive()).isFalse();
    }

    @Test
    @DisplayName("expirer positionne l'expiration a aujourd'hui")
    void expirer() {
        Publication p = creerPublication(LocalDate.now().plusDays(10));

        p.expirer();

        assertThat(p.getDateExpiration()).isEqualTo(LocalDate.now());
        assertThat(p.estActive()).isFalse();
    }

    @Test
    @DisplayName("replanifier realigne la publication sur la cloture de l'offre")
    void replanifier() {
        Publication p = creerPublication(LocalDate.now().plusDays(10));
        LocalDate nouvelle = LocalDate.now().plusDays(40);

        p.replanifier(nouvelle);

        assertThat(p.getDateExpiration()).isEqualTo(nouvelle);
    }

    @Test
    @DisplayName("replanifier refuse une date nulle")
    void replanifierRefuseNull() {
        Publication p = creerPublication(LocalDate.now().plusDays(10));

        assertThatThrownBy(() -> p.replanifier(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Deux publications sont egales par identifiant")
    void egaliteParIdentifiant() {
        Publication a = new Publication("PUB1", LocalDate.now(), LocalDate.now().plusDays(1), "AG1", "O1");
        Publication b = new Publication("PUB1", LocalDate.now(), LocalDate.now().plusDays(2), "AG2", "O2");

        assertThat(a).isEqualTo(b);
        assertThat(a).hasSameHashCodeAs(b);
    }
}


