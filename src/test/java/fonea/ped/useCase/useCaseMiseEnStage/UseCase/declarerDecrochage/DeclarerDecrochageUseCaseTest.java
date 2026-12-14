package fonea.ped.useCase.useCaseMiseEnStage.UseCase.declarerDecrochage;

import fonea.ped.usecase.miseEnStage.DeclarerDecrochageUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import fonea.ped.entity.MiseEnStage.Decrochage;
import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.MotifDecrochage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.DecrochageImpossibleException;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.entity.exceptions.RaisonDecrochageObligatoireException;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.DecrochageRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

/**
 * Tests de la déclaration d'un décrochage par l'entreprise (RG-47).
 */
class DeclarerDecrochageUseCaseTest {

    private final MiseEnStageRepository miseEnStageRepository = mock(MiseEnStageRepository.class);
    private final DecrochageRepository decrochageRepository = mock(DecrochageRepository.class);
    private final EntrepriseRepository entrepriseRepository = mock(EntrepriseRepository.class);

    private final DeclarerDecrochageUseCase useCase = new DeclarerDecrochageUseCase(
            miseEnStageRepository, decrochageRepository, entrepriseRepository);

    private static MiseEnStage stage(StatutStage statut) {
        return new MiseEnStage("MES-1", LocalDate.now(), LocalDate.now().plusMonths(3),
                statut, "SEL-1", "ENT-1");
    }

    private static MotifDecrochage motif() {
        return new MotifDecrochage("MOT-1", "Démission du diplômé", "DIPLOME");
    }

    @Test
    @DisplayName("L'entreprise déclare un décrochage avec auteur et motif conservés")
    void declareUnDecrochage() {
        MiseEnStage stage = stage(StatutStage.EN_COURS);
        when(miseEnStageRepository.trouverParId("MES-1")).thenReturn(Optional.of(stage));
        when(decrochageRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        when(decrochageRepository.prochainId()).thenReturn("DEC-1");
        when(entrepriseRepository.existeParId("ENT-1")).thenReturn(true);

        DeclarerDecrochageResponse reponse = useCase.executer(
                new DeclarerDecrochageRequest("MES-1", motif(), "ENT-1", "USER-1"));

        assertThat(reponse.getIdDecrochage()).isEqualTo("DEC-1");
        assertThat(stage.getStatutStage()).isEqualTo(StatutStage.DECROCHAGE);

        ArgumentCaptor<Decrochage> captor = ArgumentCaptor.forClass(Decrochage.class);
        verify(decrochageRepository).sauvegarder(captor.capture());
        assertThat(captor.getValue().getIdAuteur()).isEqualTo("USER-1");
        assertThat(captor.getValue().getIdMotifDecrochage()).isEqualTo("MOT-1");
        assertThat(captor.getValue().getMotif()).isEqualTo("Démission du diplômé");
    }

    @Test
    @DisplayName("Un motif obligatoire est exigé")
    void refuseSansMotif() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.EN_COURS)));
        when(decrochageRepository.existeParMiseEnStage("MES-1")).thenReturn(false);

        assertThatThrownBy(() -> useCase.executer(
                new DeclarerDecrochageRequest("MES-1", null, "ENT-1", "USER-1")))
                .isInstanceOf(RaisonDecrochageObligatoireException.class);

        verify(decrochageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un stage qui n'est pas en cours ne peut pas faire l'objet d'un décrochage")
    void refuseUnStageNonEnCours() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));

        assertThatThrownBy(() -> useCase.executer(
                new DeclarerDecrochageRequest("MES-1", motif(), "ENT-1", "USER-1")))
                .isInstanceOf(DecrochageImpossibleException.class);

        verify(decrochageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une mise en stage introuvable est signalée")
    void refuseUneMiseEnStageIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new DeclarerDecrochageRequest("MES-404", motif(), "ENT-1", "USER-1")))
                .isInstanceOf(MiseEnStageIntrouvableException.class);
    }
}
