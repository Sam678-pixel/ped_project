package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.DateInvalideException;
import fonea.ped.entity.exceptions.ModificationOffreImpossibleException;
import fonea.ped.entity.exceptions.OffreIncompleteException;
import fonea.ped.entity.exceptions.TransitionOffreImpossibleException;
import fonea.ped.entity.Offres.*;

class OffresStagesTest {

    private static OffresStages offre(StatutOffre statut) {
        return offre(statut, LocalDate.now().plusDays(30), false);
    }

    private static OffresStages offre(StatutOffre statut, LocalDate dateCloture,
                                      boolean dejaPubliee) {
        return new OffresStages(
                "O1", "Stage dev", "Description", "Kigali", 6, statut, 2,
                "P1", "D1", "C1", dateCloture, 0,
                "AG1", "AG1", null,
                LocalDateTime.now().minusDays(1), null, null, null, dejaPubliee);
    }

    @Test
    @DisplayName("Statut BROUILLON et 0 place par defaut si null")
    void doitAvoirValeursParDefaut() {
        OffresStages o = new OffresStages("O2", "Stage", "Desc", "Kigali", 3,
                null, null, "P1", "D1", "C1");
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(o.getNbrePlaces()).isZero();
        assertThat(o.getVersion()).isZero();
        assertThat(o.isDejaPubliee()).isFalse();
    }

    @Test
    @DisplayName("Le nombre de places est indicatif : une valeur negative est acceptee")
    void nombreDePlacesIndicatif() {
        OffresStages o = new OffresStages("O3", "Stage", "Desc", "Kigali", 3,
                StatutOffre.BROUILLON, -5, "P1", "D1", "C1");
        assertThat(o.getNbrePlaces()).isEqualTo(-5);
    }

    @Test
    @DisplayName("Brouillon -> En_attente par soumission")
    void doitSoumettreUneOffreComplete() {
        OffresStages o = offre(StatutOffre.BROUILLON);

        o.soumettre("AG1");

        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.EN_ATTENTE);
        assertThat(o.getDateSoumission()).isNotNull();
        assertThat(o.getVersion()).isEqualTo(1);
        assertThat(o.getIdDernierModificateur()).isEqualTo("AG1");
    }

    @Test
    @DisplayName("Une offre incomplete ne peut pas etre soumise")
    void refuseSoumissionIncomplete() {
        OffresStages o = new OffresStages("O1", "Stage", "Desc", "Kigali", 6,
                StatutOffre.BROUILLON, 2, "P1", "D1", "C1", null, 0,
                "AG1", "AG1", null, null, null, null, null, false);

        assertThatThrownBy(() -> o.soumettre("AG1"))
                .isInstanceOf(OffreIncompleteException.class);
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    @DisplayName("Seul un brouillon peut etre soumis")
    void refuseSoumissionDepuisUnAutreStatut() {
        OffresStages o = offre(StatutOffre.PUBLIEE);

        assertThatThrownBy(() -> o.soumettre("AG1"))
                .isInstanceOf(TransitionOffreImpossibleException.class);
    }

    @Test
    @DisplayName("En_attente -> Publiee : premiere publication signalee (RG-22)")
    void doitPublierUneOffreEnAttente() {
        OffresStages o = offre(StatutOffre.EN_ATTENTE);

        boolean premiere = o.publier("DIR1");

        assertThat(premiere).isTrue();
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(o.isDejaPubliee()).isTrue();
        assertThat(o.getIdValidateur()).isEqualTo("DIR1");
        assertThat(o.getDateValidation()).isNotNull();
    }

    @Test
    @DisplayName("Suspendue -> Publiee : ce n'est plus une premiere publication")
    void republierApresSuspension() {
        OffresStages o = offre(StatutOffre.SUSPENDUE, LocalDate.now().plusDays(30), true);

        boolean premiere = o.publier("DIR1");

        assertThat(premiere).isFalse();
        assertThat(o.isDejaPubliee()).isTrue();
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
    }

    @Test
    @DisplayName("Un brouillon ne peut pas etre publie directement")
    void refusePublicationDepuisBrouillon() {
        OffresStages o = offre(StatutOffre.BROUILLON);

        assertThatThrownBy(() -> o.publier("DIR1"))
                .isInstanceOf(TransitionOffreImpossibleException.class);
    }

    @Test
    @DisplayName("Publiee -> Suspendue et Suspendue -> Publiee")
    void doitSuspendreEtRepublier() {
        OffresStages o = offre(StatutOffre.PUBLIEE, LocalDate.now().plusDays(30), true);

        o.suspendre("DIR1");
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.SUSPENDUE);

        o.publier("DIR1");
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
    }

    @Test
    @DisplayName("Publiee -> Retiree et Suspendue -> Retiree")
    void doitRetirerUneOffrePublique() {
        OffresStages publiee = offre(StatutOffre.PUBLIEE);
        publiee.retirer("DIR1");
        assertThat(publiee.getStatutOffre()).isEqualTo(StatutOffre.RETIREE);

        OffresStages suspendue = offre(StatutOffre.SUSPENDUE);
        suspendue.retirer("DIR1");
        assertThat(suspendue.getStatutOffre()).isEqualTo(StatutOffre.RETIREE);
    }

    @Test
    @DisplayName("Un brouillon ne peut pas etre retire")
    void refuseRetraitDepuisBrouillon() {
        OffresStages o = offre(StatutOffre.BROUILLON);

        assertThatThrownBy(() -> o.retirer("DIR1"))
                .isInstanceOf(TransitionOffreImpossibleException.class);
    }

    @Test
    @DisplayName("Cloture a la date prevue (RG-18)")
    void doitCloturerALaDatePrevue() {
        LocalDate cloture = LocalDate.now().plusDays(1);
        OffresStages o = offre(StatutOffre.PUBLIEE, cloture, true);

        o.cloturer(cloture);

        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.CLOTUREE);
        assertThat(o.getVersion()).isEqualTo(1);
    }

    @Test
    @DisplayName("Cloture refusee avant la date prevue")
    void refuseClotureAnticipee() {
        OffresStages o = offre(StatutOffre.PUBLIEE, LocalDate.now().plusDays(5), true);

        assertThatThrownBy(() -> o.cloturer(LocalDate.now()))
                .isInstanceOf(TransitionOffreImpossibleException.class);
        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
    }

    @Test
    @DisplayName("Echeance et ouverture aux candidatures")
    void calculeEcheanceEtOuverture() {
        LocalDate demain = LocalDate.now().plusDays(1);
        OffresStages o = offre(StatutOffre.PUBLIEE, demain, true);

        assertThat(o.estEcheance(LocalDate.now())).isFalse();
        assertThat(o.estOuverteAuxCandidatures(LocalDate.now())).isTrue();

        assertThat(o.estEcheance(demain)).isTrue();
        assertThat(o.estOuverteAuxCandidatures(demain)).isFalse();
    }

    @Test
    @DisplayName("Une offre suspendue reste ouverte aux candidatures avant echeance")
    void suspendueOuverteAvantEcheance() {
        OffresStages o = offre(StatutOffre.SUSPENDUE, LocalDate.now().plusDays(2), true);

        assertThat(o.estOuverteAuxCandidatures(LocalDate.now())).isTrue();
    }

    @Test
    @DisplayName("Un brouillon et une offre cloturee ne sont pas ouverts aux candidatures")
    void statutsNonOuvertsAuxCandidatures() {
        assertThat(offre(StatutOffre.BROUILLON)
                .estOuverteAuxCandidatures(LocalDate.now())).isFalse();
        assertThat(offre(StatutOffre.EN_ATTENTE)
                .estOuverteAuxCandidatures(LocalDate.now())).isFalse();
        assertThat(offre(StatutOffre.CLOTUREE)
                .estOuverteAuxCandidatures(LocalDate.now())).isFalse();
        assertThat(offre(StatutOffre.RETIREE)
                .estOuverteAuxCandidatures(LocalDate.now())).isFalse();
    }

    @Test
    @DisplayName("Modification en brouillon : champs mis a jour et version incrementee")
    void doitModifierUnBrouillon() {
        OffresStages o = offre(StatutOffre.BROUILLON);
        LocalDate nouvelleCloture = LocalDate.now().plusDays(45);

        o.modifier("Nouveau titre", "Nouvelle description", "Gitega", 4, 3,
                "P2", "D2", "C1", nouvelleCloture, "AG2");

        assertThat(o.getIntitule()).isEqualTo("Nouveau titre");
        assertThat(o.getVilleStage()).isEqualTo("Gitega");
        assertThat(o.getNbrePlaces()).isEqualTo(3);
        assertThat(o.getDateCloture()).isEqualTo(nouvelleCloture);
        assertThat(o.getVersion()).isEqualTo(1);
        assertThat(o.getIdDernierModificateur()).isEqualTo("AG2");
    }

    @Test
    @DisplayName("Une offre publiee, cloturee ou retiree n'est pas modifiable (RG-13)")
    void refuseModificationDesStatutsFiges() {
        for (StatutOffre statut : new StatutOffre[]{
                StatutOffre.PUBLIEE, StatutOffre.CLOTUREE, StatutOffre.RETIREE}) {
            OffresStages o = offre(statut);
            assertThatThrownBy(() -> o.modifier("T", "D", "V", 3, 1,
                    "P1", "D1", "C1", LocalDate.now().plusDays(5), "AG1"))
                    .isInstanceOf(ModificationOffreImpossibleException.class);
        }
    }

    @Test
    @DisplayName("Suspendue : modifiable pour correction (RG-13)")
    void suspendueModifiable() {
        OffresStages o = offre(StatutOffre.SUSPENDUE, LocalDate.now().plusDays(20), true);

        o.modifier("Corrige", "Description", "Bujumbura", 5, 2,
                "P1", "D1", "C1", LocalDate.now().plusDays(30), "AG2");

        assertThat(o.getStatutOffre()).isEqualTo(StatutOffre.SUSPENDUE);
        assertThat(o.getIntitule()).isEqualTo("Corrige");
    }

    @Test
    @DisplayName("Modification refusee sans date de cloture")
    void refuseModificationSansDateCloture() {
        OffresStages o = offre(StatutOffre.BROUILLON);

        assertThatThrownBy(() -> o.modifier("T", "D", "V", 3, 1,
                "P1", "D1", "C1", null, "AG1"))
                .isInstanceOf(OffreIncompleteException.class);
    }

    @Test
    @DisplayName("Replanification de la date de cloture")
    void doitReplanifierLaCloture() {
        OffresStages o = offre(StatutOffre.EN_ATTENTE);
        LocalDate nouvelle = LocalDate.now().plusDays(60);

        o.replanifierDateCloture(nouvelle, "DIR1");

        assertThat(o.getDateCloture()).isEqualTo(nouvelle);
        assertThat(o.getVersion()).isEqualTo(1);
    }

    @Test
    @DisplayName("Replanification refusee avec une date passee")
    void refuseReplanificationPassee() {
        OffresStages o = offre(StatutOffre.EN_ATTENTE);

        assertThatThrownBy(() -> o.replanifierDateCloture(
                LocalDate.now().minusDays(1), "DIR1"))
                .isInstanceOf(DateInvalideException.class);
    }

    @Test
    @DisplayName("Ajout/suppression d'image : la version est incrementee (RG-20)")
    void modificationImageIncrementeLaVersion() {
        OffresStages o = offre(StatutOffre.BROUILLON);

        o.enregistrerModificationImage("AG1");

        assertThat(o.getVersion()).isEqualTo(1);
        assertThat(o.getIdDernierModificateur()).isEqualTo("AG1");
    }
}


