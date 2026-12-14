package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.usecase.LotPreselectionRepository;
import fonea.ped.usecase.*;
import fonea.ped.infrastructure.securite.*;

/**
 * Portée de lecture d'un agent de présélection (RG-31, RG-55) :
 * la matrice indique « Agent : son lot ».
 */
class PorteePreselectionTest {

    private final UtilisateurCourant utilisateurCourant = mock(UtilisateurCourant.class);
    private final AgentFoneaCourant agentFoneaCourant = mock(AgentFoneaCourant.class);
    private final LotPreselectionRepository lotPreselectionRepository =
            mock(LotPreselectionRepository.class);

    private final PorteePreselection portee = new PorteePreselection(
            utilisateurCourant, agentFoneaCourant, lotPreselectionRepository);

    @Test
    @DisplayName("Un agent de presélection est borne a ses lots")
    void agentBorneASesLots() {
        when(utilisateurCourant.possede("PRESELECTION_FAIRE")).thenReturn(true);
        when(agentFoneaCourant.idObligatoire()).thenReturn("AGT-1");
        when(lotPreselectionRepository.trouverParAgent("AGT-1")).thenReturn(List.of(
                new LotPreselection("LOT-1", "OFF-1", "AGT-1", 2,
                        List.of("CAN-1", "CAN-2")),
                new LotPreselection("LOT-2", "OFF-1", "AGT-1", 1,
                        List.of("CAN-3"))));

        assertThat(portee.estAgentDePreselection()).isTrue();
        assertThat(portee.idLotsAutorises()).containsExactlyInAnyOrder("LOT-1", "LOT-2");
        assertThat(portee.idCandidaturesAutorisees())
                .containsExactlyInAnyOrder("CAN-1", "CAN-2", "CAN-3");
    }

    @Test
    @DisplayName("Le responsable de presélection garde la vision globale")
    void responsableNonBorne() {
        when(utilisateurCourant.possede("PRESELECTION_FAIRE")).thenReturn(true);
        when(utilisateurCourant.possede("PRESELECTION_REPARTIR")).thenReturn(true);

        assertThat(portee.estAgentDePreselection()).isFalse();
        assertThat(portee.mesLots()).isEmpty();
        assertThat(portee.idCandidaturesAutorisees()).isEmpty();
    }

    @Test
    @DisplayName("Le valideur de presélection garde la vision globale")
    void valideurNonBorne() {
        when(utilisateurCourant.possede("PRESELECTION_FAIRE")).thenReturn(true);
        when(utilisateurCourant.possede("PRESELECTION_VALIDER")).thenReturn(true);

        assertThat(portee.estAgentDePreselection()).isFalse();
    }

    @Test
    @DisplayName("Un agent sans lot affecte ne voit aucune candidature")
    void agentSansLot() {
        when(utilisateurCourant.possede("PRESELECTION_FAIRE")).thenReturn(true);
        when(agentFoneaCourant.idObligatoire()).thenReturn("AGT-1");
        when(lotPreselectionRepository.trouverParAgent("AGT-1")).thenReturn(List.of());

        assertThat(portee.estAgentDePreselection()).isTrue();
        assertThat(portee.idCandidaturesAutorisees()).isEmpty();
    }

    @Test
    @DisplayName("Un utilisateur sans PRESELECTION_FAIRE n'est pas un agent")
    void sansPermission() {
        when(utilisateurCourant.possede("PRESELECTION_FAIRE")).thenReturn(false);

        assertThat(portee.estAgentDePreselection()).isFalse();
        assertThat(portee.idLotsAutorises()).isEmpty();
    }
}


