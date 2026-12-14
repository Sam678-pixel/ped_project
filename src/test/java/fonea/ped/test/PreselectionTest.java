package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.TransitionCandidatureImpossibleException;
import fonea.ped.entity.recrutement.*;

class PreselectionTest {

    private Preselection creerPreselection(StatutCandidature statut) {
        return new Preselection("PRE1", LocalDate.of(2026, 10, 1), statut, "AG1", "CAND1");
    }

    @Test
    @DisplayName("Statut EN_ATTENTE par defaut si null")
    void statutParDefaut() {
        assertThat(creerPreselection(null).getStatutPreselection())
                .isEqualTo(StatutCandidature.EN_ATTENTE);
        assertThat(creerPreselection(null).getStatut())
                .isEqualTo(StatutCandidature.EN_ATTENTE);
    }

    @Test
    @DisplayName("Changer le statut de la preselection")
    void doitChangerStatut() {
        Preselection p = creerPreselection(null);
        p.changerStatut(StatutCandidature.PRESELECTIONNEE);
        assertThat(p.getStatutPreselection()).isEqualTo(StatutCandidature.PRESELECTIONNEE);
        assertThat(p.getStatut()).isEqualTo(StatutCandidature.PRESELECTIONNEE);
    }

    @Test
    @DisplayName("Refuser un statut null")
    void refuserStatutNull() {
        Preselection p = creerPreselection(null);
        assertThatThrownBy(() -> p.changerStatut(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Getters de la preselection")
    void getters() {
        Preselection p = creerPreselection(StatutCandidature.PRESELECTIONNEE);
        assertThat(p.getIdPreselection()).isEqualTo("PRE1");
        assertThat(p.getDatePreselection()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(p.getIdAgent()).isEqualTo("AG1");
        assertThat(p.getIdCandidature()).isEqualTo("CAND1");
    }

    @Test
    @DisplayName("Egalite basee sur l'identifiant")
    void egaliteParId() {
        assertThat(creerPreselection(null))
                .isEqualTo(new Preselection("PRE1", LocalDate.now(), StatutCandidature.REJETEE, "X", "Y"));
    }

    @Test
    @DisplayName("La validation fixe une validite de trois mois (RG-37, RG-38)")
    void validationFixeTroisMois() {
        Preselection p = creerPreselection(StatutCandidature.PRESELECTIONNEE);

        p.valider(LocalDate.of(2026, 1, 31));

        assertThat(p.estValidee()).isTrue();
        assertThat(p.getDateValidation()).isEqualTo(LocalDate.of(2026, 1, 31));
        assertThat(p.getDateFinValidite()).isEqualTo(LocalDate.of(2026, 4, 30));
    }

    @Test
    @DisplayName("Une preselection non positive ne peut etre validee")
    void validationRefuseeSiNonPreselectionnee() {
        Preselection p = creerPreselection(StatutCandidature.EN_ATTENTE);

        assertThatThrownBy(() -> p.valider(LocalDate.now()))
                .isInstanceOf(TransitionCandidatureImpossibleException.class);
    }

    @Test
    @DisplayName("La presélection est perimee a la date de fin de validite")
    void perimeeALaDateDeFin() {
        Preselection p = creerPreselection(StatutCandidature.PRESELECTIONNEE);
        p.valider(LocalDate.of(2026, 1, 1));

        assertThat(p.estPerimee(LocalDate.of(2026, 3, 31))).isFalse();
        assertThat(p.estPerimee(LocalDate.of(2026, 4, 1))).isTrue();
    }

    @Test
    @DisplayName("La caducite ne vise que les preselections positives")
    void caducite() {
        Preselection p = creerPreselection(StatutCandidature.PRESELECTIONNEE);
        p.valider(LocalDate.of(2026, 1, 1));

        p.marquerCaduque();

        assertThat(p.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(p.estPerimee(LocalDate.of(2026, 5, 1))).isFalse();
    }

    @Test
    @DisplayName("Le rattachement au lot est obligatoire")
    void affectationAuLot() {
        Preselection p = creerPreselection(StatutCandidature.PRESELECTIONNEE);

        p.affecterAuLot("LOT-1");

        assertThat(p.getIdLot()).isEqualTo("LOT-1");
        assertThatThrownBy(() -> p.affecterAuLot(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Une preselection selectionnee peut devenir caduque si le diplome est en stage ailleurs (RG-44)")
    void caduciteApresSelection() {
        Preselection p = creerPreselection(StatutCandidature.SELECTIONNEE);

        p.marquerCaduque();

        assertThat(p.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);
    }
}


