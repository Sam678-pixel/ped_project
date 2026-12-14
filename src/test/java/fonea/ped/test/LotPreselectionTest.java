package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.LotPreselectionDejaValideException;
import fonea.ped.entity.exceptions.TransitionLotImpossibleException;
import fonea.ped.entity.recrutement.*;

class LotPreselectionTest {

    private LotPreselection lot() {
        return new LotPreselection("LOT-1", "OFF-1", "AG-1", 2,
                List.of("CAND-1", "CAND-2"));
    }

    @Test
    @DisplayName("Un lot est affecte par defaut")
    void statutParDefaut() {
        assertThat(lot().getStatut()).isEqualTo(StatutLot.AFFECTE);
        assertThat(lot().estValide()).isFalse();
    }

    @Test
    @DisplayName("Demarrer un lot le passe en cours")
    void demarrer() {
        LotPreselection lot = lot();

        lot.demarrer();

        assertThat(lot.getStatut()).isEqualTo(StatutLot.EN_COURS);
    }

    @Test
    @DisplayName("Valider un lot enregistre sa date (RG-33)")
    void valider() {
        LotPreselection lot = lot();
        LocalDate date = LocalDate.of(2026, 2, 1);

        lot.valider(date);

        assertThat(lot.estValide()).isTrue();
        assertThat(lot.getStatut()).isEqualTo(StatutLot.VALIDE);
        assertThat(lot.getDateValidation()).isEqualTo(date);
    }

    @Test
    @DisplayName("Un lot deja valide ne peut etre revalide ni rouvert")
    void refuserDoubleValidation() {
        LotPreselection lot = lot();
        lot.valider(LocalDate.now());

        assertThatThrownBy(() -> lot.valider(LocalDate.now()))
                .isInstanceOf(LotPreselectionDejaValideException.class);
        assertThatThrownBy(lot::demarrer)
                .isInstanceOf(TransitionLotImpossibleException.class);
    }

    @Test
    @DisplayName("Un lot ne peut pas contenir deux fois la meme candidature")
    void refuserDoublon() {
        assertThatThrownBy(() -> new LotPreselection("LOT-1", "OFF-1", "AG-1", 2,
                List.of("CAND-1", "CAND-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Contenu et quota effectif du lot")
    void contenuEtQuota() {
        LotPreselection lot = lot();

        assertThat(lot.contient("CAND-1")).isTrue();
        assertThat(lot.contient("CAND-3")).isFalse();
        assertThat(lot.taille()).isEqualTo(2);
        assertThat(lot.quotaEffectif()).isEqualTo(2);

        LotPreselection sansQuota = new LotPreselection("LOT-2", "OFF-1", "AG-1", 0,
                List.of("CAND-1"));
        assertThat(sansQuota.quotaEffectif()).isEqualTo(1);
    }
}


