package fonea.ped.test;

import fonea.ped.usecase.convention.ValiderConventionUseCase;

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

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.entity.exceptions.ConventionDejaResilieeException;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationRepository;
import fonea.ped.usecase.notification.NotificationsUtilisateur;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.notification.DiffusionNotifications;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.parametres.CompetenceRepository;
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;

/**
 * Tests du cas d'usage « le FONEA valide une convention ».
 */
class ValiderConventionUseCaseTest {

    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final ValiderConventionUseCase useCase =
            new ValiderConventionUseCase(conventionRepository);

    private static Convention convention(StatutConvention statut) {
        return new Convention(
                "CNV-1",
                LocalDate.now().plusDays(10),
                10.0,
                5.0,
                statut,
                new TypeConvention("TYP_STAGE"),
                "ENT-1",
                "storage/conventions/CNV-1.pdf",
                "hash-1");
    }

    @Test
    @DisplayName("Une convention introuvable est signalee")
    void refuseUneConventionIntrouvable() {
        when(conventionRepository.trouverParId("CNV-X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(new ValiderConventionRequest("CNV-X")))
                .isInstanceOf(ConventionIntrouvableException.class);
    }

    @Test
    @DisplayName("Une convention resiliee ne peut plus etre validee")
    void refuseUneConventionResiliee() {
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention(StatutConvention.RESILIEE)));

        assertThatThrownBy(() -> useCase.executer(new ValiderConventionRequest("CNV-1")))
                .isInstanceOf(ConventionDejaResilieeException.class);

        verify(conventionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Valider une convention deja active est idempotent")
    void neReecritPasUneConventionDejaActive() {
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention(StatutConvention.ACTIVE)));

        ValiderConventionResponse reponse =
                useCase.executer(new ValiderConventionRequest("CNV-1"));

        assertThat(reponse.getStatut()).isEqualTo(StatutConvention.ACTIVE);
        verify(conventionRepository, never()).sauvegarder(any());
    }
}








