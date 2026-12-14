package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.ContratDejaTraiteException;
import fonea.ped.entity.insertion.*;

class ContratTest {

    @Test
    @DisplayName("Creer un contrat avec 6 arguments le place en attente")
    void doitCreerContrat() {
        Contrat c = new Contrat("CT1", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 9, 1),
                150000.0, "T1", "I1");
        assertThat(c.getIdContrat()).isEqualTo("CT1");
        assertThat(c.getDateDebut()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(c.getDateFin()).isEqualTo(LocalDate.of(2027, 9, 1));
        assertThat(c.getSalaire()).isEqualTo(150000.0);
        assertThat(c.getIdTypeContrat()).isEqualTo("T1");
        assertThat(c.getIdInsertion()).isEqualTo("I1");
        assertThat(c.getStatut()).isEqualTo(StatutContrat.EN_ATTENTE);
    }

    @Test
    @DisplayName("Creer un contrat avec un statut explicite")
    void doitCreerContratAvecStatut() {
        Contrat c = new Contrat("CT2", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 9, 1),
                200000.0, "T2", "I2", StatutContrat.EN_ATTENTE);
        assertThat(c.getStatut()).isEqualTo(StatutContrat.EN_ATTENTE);
        assertThat(c.getSalaire()).isEqualTo(200000.0);
    }

    @Test
    @DisplayName("Les statuts de contrat couvrent le cycle creation, reponse et execution")
    void statutsDisponibles() {
        assertThat(StatutContrat.values()).contains(
                StatutContrat.EN_ATTENTE,
                StatutContrat.ACTIF,
                StatutContrat.REFUSE,
                StatutContrat.TERMINE,
                StatutContrat.RESILIE,
                StatutContrat.INACTIVE);
    }

    @Test
    @DisplayName("Le diplome accepte le contrat : statut ACTIF et date de reponse")
    void doitAccepter() {
        Contrat c = new Contrat("CT3", LocalDate.of(2026, 9, 1), null,
                150000.0, "T3", "I3");
        LocalDate reponse = LocalDate.of(2026, 8, 20);

        c.accepter(reponse);

        assertThat(c.getStatut()).isEqualTo(StatutContrat.ACTIF);
        assertThat(c.getDateReponse()).isEqualTo(reponse);
        assertThat(c.estAccepte()).isTrue();
        assertThat(c.estEnAttente()).isFalse();
        assertThat(c.getMotifRefus()).isNull();
    }

    @Test
    @DisplayName("Le diplome refuse le contrat : statut REFUSE, date et motif")
    void doitRefuser() {
        Contrat c = new Contrat("CT4", LocalDate.of(2026, 9, 1), null,
                150000.0, "T4", "I4");
        LocalDate reponse = LocalDate.of(2026, 8, 21);

        c.refuser(reponse, "  Poste trop eloigne  ");

        assertThat(c.getStatut()).isEqualTo(StatutContrat.REFUSE);
        assertThat(c.getDateReponse()).isEqualTo(reponse);
        assertThat(c.getMotifRefus()).isEqualTo("Poste trop eloigne");
        assertThat(c.estRefuse()).isTrue();
    }

    @Test
    @DisplayName("Un contrat deja accepte ne peut pas recevoir une seconde reponse")
    void refuseUneSecondeReponse() {
        Contrat c = new Contrat("CT5", LocalDate.of(2026, 9, 1), null,
                150000.0, "T5", "I5");
        c.accepter(LocalDate.now());

        assertThatThrownBy(() -> c.refuser(LocalDate.now(), "Motif"))
                .isInstanceOf(ContratDejaTraiteException.class);
    }

    @Test
    @DisplayName("Equals et hashCode sur idContrat")
    void equalsHashCode() {
        Contrat c1 = new Contrat("CT9", LocalDate.now(), LocalDate.now().plusMonths(2), 150000.0, "T9", "I9");
        Contrat c2 = new Contrat("CT9", LocalDate.now(), LocalDate.now().plusMonths(2), 200000.0, "T10", "I10");
        Contrat c3 = new Contrat("CT10", LocalDate.now(), LocalDate.now().plusMonths(2), 150000.0, "T9", "I9");
        assertThat(c1).isEqualTo(c2);
        assertThat(c1.hashCode()).isEqualTo(c2.hashCode());
        assertThat(c1).isNotEqualTo(c3);
    }
}


