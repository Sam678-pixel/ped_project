package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.DureeStageDepasseeException;
import fonea.ped.entity.exceptions.MiseEnStageDejaAnnuleeException;
import fonea.ped.entity.MiseEnStage.*;

class MiseEnStageTest {

    @Test
    @DisplayName("Creer une mise en stage avec statut EN_COURS par defaut")
    void doitAvoirStatutEnCoursParDefaut() {
        MiseEnStage ms = new MiseEnStage("MS1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                null, "S1", "E1");
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
    }

    @Test
    @DisplayName("Demarrer un stage en cours sans date de debut la renseigne")
    void doitDemarrerStageSansDateDeDebut() {
        MiseEnStage ms = new MiseEnStage("MS2", null, LocalDate.of(2026, 12, 1),
                StatutStage.EN_COURS, "S2", "E2");
        ms.demarrer();
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
        assertThat(ms.getDateDebut()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("Demarrer est idempotent et conserve la date de debut planifiee")
    void demarrerEstIdempotent() {
        LocalDate debutPlanifie = LocalDate.of(2026, 9, 15);
        MiseEnStage ms = new MiseEnStage("MS19", debutPlanifie, LocalDate.of(2026, 12, 15),
                StatutStage.EN_COURS, "S19", "E19");
        ms.demarrer();
        ms.demarrer();
        assertThat(ms.getDateDebut()).isEqualTo(debutPlanifie);
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
    }

    @Test
    @DisplayName("Ne pas demarrer un stage termine ou annule")
    void nePasDemarrerStageNonEnCours() {
        MiseEnStage termine = new MiseEnStage("MS3", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.TERMINEE, "S3", "E3");
        assertThatThrownBy(termine::demarrer).isInstanceOf(IllegalStateException.class);

        MiseEnStage annule = new MiseEnStage("MS20", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.ANNULEE, "S20", "E20");
        assertThatThrownBy(annule::demarrer).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Terminer un stage en cours")
    void doitTerminerStage() {
        MiseEnStage ms = new MiseEnStage("MS4", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.EN_COURS, "S4", "E4");
        ms.terminer();
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.TERMINEE);
        assertThat(ms.getDateFin()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("Ne pas terminer un stage qui n'est pas en cours")
    void nePasTerminerStageNonEnCours() {
        MiseEnStage ms = new MiseEnStage("MS5", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.ANNULEE, "S5", "E5");
        assertThatThrownBy(ms::terminer).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Changer le statut d'un stage")
    void doitChangerStatut() {
        MiseEnStage ms1 = new MiseEnStage("MS6", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.EN_COURS, "S6", "E6");
        ms1.changerStatut(StatutStage.ANNULEE);
        assertThat(ms1.getStatutStage()).isEqualTo(StatutStage.ANNULEE);

        MiseEnStage ms2 = new MiseEnStage("MS7", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.EN_COURS, "S7", "E7");
        ms2.changerStatut(StatutStage.DECROCHAGE);
        assertThat(ms2.getStatutStage()).isEqualTo(StatutStage.DECROCHAGE);
    }

    @Test
    @DisplayName("Refuser un statut null")
    void nePasChangerStatutNull() {
        MiseEnStage ms = new MiseEnStage("MS8", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.EN_COURS, "S8", "E8");
        assertThatThrownBy(() -> ms.changerStatut(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("estEnCours vrai uniquement pour EN_COURS")
    void estEnCoursSelonStatut() {
        MiseEnStage enCours = new MiseEnStage("MS9", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.EN_COURS, "S9", "E9");
        MiseEnStage terminee = new MiseEnStage("MS10", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                StatutStage.TERMINEE, "S10", "E10");
        assertThat(enCours.estEnCours()).isTrue();
        assertThat(terminee.estEnCours()).isFalse();
    }

    @Test
    @DisplayName("Calculer la duree restante en jours")
    void doitCalculerDureeRestante() {
        MiseEnStage ms = new MiseEnStage("MS11", LocalDate.now().minusDays(5), LocalDate.now().plusDays(10),
                StatutStage.EN_COURS, "S11", "E11");
        assertThat(ms.calculerDureeRestante()).isEqualTo(10);
    }

    @Test
    @DisplayName("Une duree restante nulle si la date de fin est depassee")
    void dureeRestanteNulleSiDepassee() {
        MiseEnStage ms = new MiseEnStage("MS12", LocalDate.now().minusDays(30), LocalDate.now().minusDays(1),
                StatutStage.EN_COURS, "S12", "E12");
        assertThat(ms.calculerDureeRestante()).isZero();
    }

    @Test
    @DisplayName("Impossible de calculer la duree restante sans date de fin")
    void dureeRestanteSansDateFin() {
        MiseEnStage ms = new MiseEnStage("MS13", LocalDate.now(), null,
                StatutStage.EN_COURS, "S13", "E13");
        assertThatThrownBy(ms::calculerDureeRestante)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Equals et hashCode sur idMiseStage")
    void equalsHashCode() {
        MiseEnStage ms1 = new MiseEnStage("MS14", LocalDate.now(), LocalDate.now().plusMonths(3),
                StatutStage.EN_COURS, "S14", "E14");
        MiseEnStage ms2 = new MiseEnStage("MS14", LocalDate.now(), LocalDate.now().plusMonths(3),
                StatutStage.TERMINEE, "S15", "E15");
        MiseEnStage ms3 = new MiseEnStage("MS15", LocalDate.now(), LocalDate.now().plusMonths(3),
                StatutStage.EN_COURS, "S14", "E14");
        assertThat(ms1).isEqualTo(ms2);
        assertThat(ms1.hashCode()).isEqualTo(ms2.hashCode());
        assertThat(ms1).isNotEqualTo(ms3);
    }

    @Test
    @DisplayName("Un stage renouvele reste EN_COURS puis peut etre termine")
    void renouvellementResteEnCoursPuisPeutEtreTermine() {
        MiseEnStage ms = new MiseEnStage("MS16", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 4, 1),
                StatutStage.EN_COURS, "S16", "E16");
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
        ms.terminer();
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.TERMINEE);
    }

    @Test
    @DisplayName("Annuller une mise en stage conserve auteur, date et motif")
    void doitAnnulerAvecTrace() {
        MiseEnStage ms = new MiseEnStage("MS17", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), StatutStage.EN_COURS, "S17", "E17");

        ms.annuler("RESP-1", LocalDateTime.of(2026, 10, 1, 10, 0), "Erreur de dossier");

        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.ANNULEE);
        assertThat(ms.getIdAuteurAnnulation()).isEqualTo("RESP-1");
        assertThat(ms.getDateAnnulation()).isEqualTo(LocalDateTime.of(2026, 10, 1, 10, 0));
        assertThat(ms.getMotifAnnulation()).isEqualTo("Erreur de dossier");
    }

    @Test
    @DisplayName("Une mise en stage deja annulee ne peut pas etre annulee deux fois")
    void refuseUneDoubleAnnulation() {
        MiseEnStage ms = new MiseEnStage("MS18", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), StatutStage.ANNULEE, "S18", "E18");

        assertThatThrownBy(() -> ms.annuler("RESP-1", LocalDateTime.now(), "Motif"))
                .isInstanceOf(MiseEnStageDejaAnnuleeException.class);
    }

    @Test
    @DisplayName("Renouveler met a jour les dates et laisse le stage en cours")
    void doitRenouveler() {
        MiseEnStage ms = new MiseEnStage("MS21", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), StatutStage.TERMINEE, "S21", "E21");
        LocalDate nouveauDebut = LocalDate.of(2026, 12, 2);
        LocalDate nouvelleFin = LocalDate.of(2027, 3, 1);

        ms.renouveler(nouveauDebut, nouvelleFin);

        assertThat(ms.getDateDebut()).isEqualTo(nouveauDebut);
        assertThat(ms.getDateFin()).isEqualTo(nouvelleFin);
        assertThat(ms.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
    }

    @Test
    @DisplayName("Une periode de renouvellement de plus de trois mois est refusee")
    void refuseUnePeriodeDeRenouvellementTropLongue() {
        MiseEnStage ms = new MiseEnStage("MS22", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), StatutStage.TERMINEE, "S22", "E22");

        assertThatThrownBy(() -> ms.renouveler(
                LocalDate.of(2026, 12, 2), LocalDate.of(2027, 3, 3)))
                .isInstanceOf(DureeStageDepasseeException.class);
    }

    @Test
    @DisplayName("Le marqueur sans insertion reflete l'issue du stage")
    void marqueurSansInsertion() {
        MiseEnStage ms = new MiseEnStage("MS23", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), StatutStage.TERMINEE, "S23", "E23");
        assertThat(ms.isSansInsertion()).isFalse();

        ms.marquerSansInsertion(true);
        assertThat(ms.isSansInsertion()).isTrue();

        // Le diplome a accepte le contrat : le stage n'est plus sans insertion.
        ms.marquerSansInsertion(false);
        assertThat(ms.isSansInsertion()).isFalse();
    }

    @Test
    @DisplayName("Le constructeur a dix arguments restaure le marqueur sans insertion")
    void constructeurAvecSansInsertion() {
        MiseEnStage ms = new MiseEnStage("MS24", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), StatutStage.TERMINEE, "S24", "E24",
                null, null, null, true);

        assertThat(ms.isSansInsertion()).isTrue();
    }
}


