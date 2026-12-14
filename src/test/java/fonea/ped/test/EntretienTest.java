package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.AuteurDecisionObligatoireException;
import fonea.ped.entity.exceptions.EntretienDejaAnnuleException;
import fonea.ped.entity.exceptions.MotifCandidatureObligatoireException;
import fonea.ped.entity.recrutement.*;

class EntretienTest {

    private static final LocalDateTime DEMAIN = LocalDateTime.now().plusDays(1);

    private Entretien creerEntretien() {
        return new Entretien("ENT-1", DEMAIN, StatutEntretien.PLANIFIE, "SEL-1",
                "UTIL-1", null);
    }

    @Test
    @DisplayName("Un entretien planifie est actif")
    void planifieEstActif() {
        Entretien entretien = creerEntretien();

        assertThat(entretien.estActif()).isTrue();
        assertThat(entretien.estAnnule()).isFalse();
        assertThat(entretien.getStatut()).isEqualTo(StatutEntretien.PLANIFIE);
    }

    @Test
    @DisplayName("Le report change la date et le statut")
    void reporterChangeDateEtStatut() {
        Entretien entretien = creerEntretien();
        LocalDateTime nouvelleDate = DEMAIN.plusDays(2);

        entretien.reporter(nouvelleDate, "UTIL-2", "Indisponibilite");

        assertThat(entretien.getDateHeure()).isEqualTo(nouvelleDate);
        assertThat(entretien.getStatut()).isEqualTo(StatutEntretien.REPORTE);
        assertThat(entretien.getIdAuteur()).isEqualTo("UTIL-2");
        assertThat(entretien.getMotif()).isEqualTo("Indisponibilite");
        assertThat(entretien.estActif()).isTrue();
    }

    @Test
    @DisplayName("L'annulation conserve auteur, motif et rend l'entretien inactif")
    void annulerConserveLaTrace() {
        Entretien entretien = creerEntretien();

        entretien.annuler("UTIL-2", "Candidat indisponible");

        assertThat(entretien.getStatut()).isEqualTo(StatutEntretien.ANNULE);
        assertThat(entretien.getIdAuteur()).isEqualTo("UTIL-2");
        assertThat(entretien.getMotif()).isEqualTo("Candidat indisponible");
        assertThat(entretien.estActif()).isFalse();
        assertThat(entretien.estAnnule()).isTrue();
    }

    @Test
    @DisplayName("Un entretien annule ne peut plus etre reporte ni annule")
    void refuserOperationSurEntretienAnnule() {
        Entretien entretien = creerEntretien();
        entretien.annuler("UTIL-2", "Candidat indisponible");

        assertThatThrownBy(() -> entretien.reporter(DEMAIN.plusDays(3), "UTIL-2", "Test"))
                .isInstanceOf(EntretienDejaAnnuleException.class);
        assertThatThrownBy(() -> entretien.annuler("UTIL-2", "Test"))
                .isInstanceOf(EntretienDejaAnnuleException.class);
    }

    @Test
    @DisplayName("L'annulation exige un auteur et un motif (RG-29)")
    void annulationExigeAuteurEtMotif() {
        assertThatThrownBy(() -> creerEntretien().annuler(null, "Motif"))
                .isInstanceOf(AuteurDecisionObligatoireException.class);
        assertThatThrownBy(() -> creerEntretien().annuler("UTIL-1", " "))
                .isInstanceOf(MotifCandidatureObligatoireException.class);
    }

    @Test
    @DisplayName("La date de l'entretien est obligatoire")
    void dateObligatoire() {
        assertThatThrownBy(() -> new Entretien("ENT-1", null,
                StatutEntretien.PLANIFIE, "SEL-1", "UTIL-1", null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}


