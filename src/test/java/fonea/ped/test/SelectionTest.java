package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import fonea.ped.entity.recrutement.*;

class SelectionTest {

    private Selection creerSelection(StatutCandidature statut) {
        return new Selection("SEL1", LocalDate.of(2026, 10, 15), statut, "PRE1");
    }

    @Test
    @DisplayName("Statut EN_ATTENTE par defaut si null")
    void statutParDefaut() {
        assertThat(creerSelection(null).getStatutSelection())
                .isEqualTo(StatutCandidature.EN_ATTENTE);
    }

    @Test
    @DisplayName("estValidee vrai uniquement pour SELECTIONNEE")
    void estValideeSelonStatut() {
        assertThat(creerSelection(StatutCandidature.SELECTIONNEE).estValidee()).isTrue();
        assertThat(creerSelection(StatutCandidature.EN_ATTENTE).estValidee()).isFalse();
        assertThat(creerSelection(StatutCandidature.REJETEE).estValidee()).isFalse();
    }

    @Test
    @DisplayName("Changer le statut de la selection")
    void doitChangerStatut() {
        Selection s = creerSelection(null);
        s.changerStatut(StatutCandidature.SELECTIONNEE);
        assertThat(s.getStatutSelection()).isEqualTo(StatutCandidature.SELECTIONNEE);
        assertThat(s.estValidee()).isTrue();
    }

    @Test
    @DisplayName("Refuser un statut null")
    void refuserStatutNull() {
        Selection s = creerSelection(null);
        assertThatThrownBy(() -> s.changerStatut(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Confirmer une selection rejetee leve une exception")
    void refuserConfirmationSelectionRejetee() {
        Selection s = creerSelection(StatutCandidature.REJETEE);
        assertThatThrownBy(s::confirmer)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Confirmer une selection en cours la valide")
    void confirmerDoitValiderSelection() {
        Selection s = creerSelection(StatutCandidature.EN_ATTENTE);
        s.confirmer();
        assertThat(s.estValidee()).isTrue();
    }

    @Test
    @DisplayName("Getters et egalite par identifiant")
    void gettersEtEgalite() {
        Selection s = creerSelection(StatutCandidature.EN_ATTENTE);
        assertThat(s.getIdSelection()).isEqualTo("SEL1");
        assertThat(s.getDateSelection()).isEqualTo(LocalDate.of(2026, 10, 15));
        assertThat(s.getIdPreselection()).isEqualTo("PRE1");
        assertThat(s).isEqualTo(new Selection("SEL1", LocalDate.now(), StatutCandidature.REJETEE, "AUTRE"));
    }

    @Test
    @DisplayName("L'annulation conserve auteur, date et motif (RG-28, RG-29)")
    void annulerConserveLaTrace() {        Selection s = creerSelection(StatutCandidature.SELECTIONNEE);
        java.time.LocalDateTime date = java.time.LocalDateTime.now();

        s.annuler("UTIL-1", date, "Candidat indisponible");

        assertThat(s.estAnnulee()).isTrue();
        assertThat(s.getIdAuteurAnnulation()).isEqualTo("UTIL-1");
        assertThat(s.getDateAnnulation()).isEqualTo(date);
        assertThat(s.getMotifAnnulation()).isEqualTo("Candidat indisponible");
    }

    @Test
    @DisplayName("Une selection en attente peut aussi etre annulee")
    void annulerSelectionEnAttente() {
        Selection s = creerSelection(StatutCandidature.EN_ATTENTE);

        s.annuler("UTIL-1", java.time.LocalDateTime.now(), "Entretien annule");

        assertThat(s.estAnnulee()).isTrue();
    }

    @Test
    @DisplayName("Une selection deja annulee ne peut pas etre annulee deux fois")
    void refuserDoubleAnnulation() {
        Selection s = creerSelection(StatutCandidature.SELECTIONNEE);
        s.annuler("UTIL-1", java.time.LocalDateTime.now(), "Motif");

        assertThatThrownBy(() -> s.annuler("UTIL-2", java.time.LocalDateTime.now(), "Autre"))
                .isInstanceOf(fonea.ped.entity.exceptions.SelectionDejaAnnuleeException.class);
    }

    @Test
    @DisplayName("Une selection en stage n'est pas annulable par l'entreprise (RG-28)")
    void refuserAnnulationSelectionValidee() {
        Selection s = creerSelection(StatutCandidature.VALIDEE);

        assertThatThrownBy(() -> s.annuler("UTIL-1", java.time.LocalDateTime.now(), "Motif"))
                .isInstanceOf(fonea.ped.entity.exceptions.SelectionNonAnnulableException.class);
    }

    @Test
    @DisplayName("L'annulation exige un auteur et un motif (RG-29)")
    void annulationExigeAuteurEtMotif() {
        assertThatThrownBy(() -> creerSelection(StatutCandidature.SELECTIONNEE)
                .annuler(null, java.time.LocalDateTime.now(), "Motif"))
                .isInstanceOf(fonea.ped.entity.exceptions.AuteurDecisionObligatoireException.class);
        assertThatThrownBy(() -> creerSelection(StatutCandidature.SELECTIONNEE)
                .annuler("UTIL-1", java.time.LocalDateTime.now(), " "))
                .isInstanceOf(fonea.ped.entity.exceptions.MotifCandidatureObligatoireException.class);
    }

    @Test
    @DisplayName("Une selection rendue caduque par une mise en stage ailleurs est tracee (RG-44)")
    void marquerCaduqueParMiseEnStageAilleurs() {
        Selection s = creerSelection(StatutCandidature.SELECTIONNEE);

        s.marquerCaduque(MotifsCandidature.MISE_EN_STAGE_AILLEURS);

        assertThat(s.getStatutSelection()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(s.getIdAuteurAnnulation()).isEqualTo(Candidature.AUTEUR_SYSTEME);
        assertThat(s.getDateAnnulation()).isNotNull();
        assertThat(s.getMotifAnnulation())
                .isEqualTo(MotifsCandidature.MISE_EN_STAGE_AILLEURS);
    }
}


