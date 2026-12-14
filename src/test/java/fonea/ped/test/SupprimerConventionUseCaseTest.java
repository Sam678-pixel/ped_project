package fonea.ped.test;

import fonea.ped.usecase.convention.SupprimerConventionUseCase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.ResiliationMotif;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.entity.exceptions.SuppressionConventionImpossibleException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.ResiliationMotifRepository;
import fonea.ped.usecase.ResiliationRepository;
import fonea.ped.usecase.offres.OffreRepository;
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

/** Tests de la suppression d'une convention (RG-08). */
class SupprimerConventionUseCaseTest {

    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final ResiliationRepository resiliationRepository = mock(ResiliationRepository.class);
    private final ResiliationMotifRepository resiliationMotifRepository =
            mock(ResiliationMotifRepository.class);
    private final SupprimerConventionUseCase useCase = new SupprimerConventionUseCase(
            conventionRepository, offreRepository,
            resiliationRepository, resiliationMotifRepository);

    private static Convention convention() {
        return new Convention(
                "CNV-1", LocalDate.now().plusDays(10), 10.0, 5.0,
                StatutConvention.ACTIVE, new TypeConvention("TYP_STAGE"), "ENT-1",
                "storage/conventions/CNV-1.pdf", "hash-1");
    }

    @Test
    @DisplayName("Une convention sans offre rattachée est supprimée")
    void supprimeUneConventionSansOffre() {
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention()));
        when(offreRepository.trouverParConvention("CNV-1")).thenReturn(List.of());

        useCase.executer("CNV-1");

        verify(conventionRepository).supprimer("CNV-1");
    }

    @Test
    @DisplayName("Les traces de résiliation sont supprimées avec la convention")
    void supprimeLesTracesDeResiliation() {
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention()));
        when(offreRepository.trouverParConvention("CNV-1")).thenReturn(List.of());
        Resiliation resiliation = new Resiliation(
                "RSL-1", LocalDate.now().minusDays(5), "USR-DG", "CNV-1");
        when(resiliationRepository.trouverParConvention("CNV-1"))
                .thenReturn(List.of(resiliation));
        when(resiliationMotifRepository.trouverParResiliation("RSL-1"))
                .thenReturn(List.of(new ResiliationMotif("RSL-1", "MR-1")));

        useCase.executer("CNV-1");

        verify(resiliationMotifRepository).supprimer("RSL-1", "MR-1");
        verify(resiliationRepository).supprimer("RSL-1");
        verify(conventionRepository).supprimer("CNV-1");
    }

    @Test
    @DisplayName("Une convention avec une offre rattachée n'est pas supprimable (RG-08)")
    void refuseSiDesOffresSontRattachees() {
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention()));
        OffresStages offre = new OffresStages(
                "OFF-1", "Stage", "Description", "Bujumbura", 6, StatutOffre.BROUILLON, 2,
                "POS-1", "DOM-1", "CNV-1", LocalDate.now().plusDays(30), 0,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(1), null, null, null, false);
        when(offreRepository.trouverParConvention("CNV-1")).thenReturn(List.of(offre));

        assertThatThrownBy(() -> useCase.executer("CNV-1"))
                .isInstanceOf(SuppressionConventionImpossibleException.class);

        verify(conventionRepository, never()).supprimer(any());
    }

    @Test
    @DisplayName("Une convention introuvable est signalée")
    void refuseUneConventionIntrouvable() {
        when(conventionRepository.trouverParId("CNV-9")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer("CNV-9"))
                .isInstanceOf(ConventionIntrouvableException.class);
    }
}








