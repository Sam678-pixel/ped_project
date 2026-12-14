package fonea.ped.test;

import fonea.ped.usecase.preselection.CaducitePreselectionsUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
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

class CaducitePreselectionsUseCaseTest {

    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final NotificationsRecrutement notifications = mock(NotificationsRecrutement.class);
    private final CaducitePreselectionsUseCase useCase =
            new CaducitePreselectionsUseCase(preselectionRepository, candidatureRepository,
                    notifications);

    @Test
    @DisplayName("Les preselections perimees et leurs candidatures deviennent caduques (RG-38)")
    void rendCaduquesLesPreselectionsPerimees() {
        Preselection preselection = new Preselection("PRE-1", LocalDate.of(2025, 12, 1),
                StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1");
        preselection.valider(LocalDate.of(2026, 1, 1));
        Candidature candidature = new Candidature("CAND-1", LocalDate.of(2025, 11, 1),
                StatutCandidature.PRESELECTIONNEE, "DIP-1", "PUB-1", List.of());

        when(preselectionRepository.trouverPerimees(LocalDate.of(2026, 5, 1)))
                .thenReturn(List.of(preselection));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidature));

        int resultat = useCase.executer(LocalDate.of(2026, 5, 1));

        assertThat(resultat).isEqualTo(1);
        assertThat(preselection.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(candidature.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        verify(preselectionRepository).sauvegarder(preselection);
        verify(candidatureRepository).sauvegarder(candidature);
        verify(notifications).notifierCandidatDeCandidature(
                eq("CAND-1"), eq(NotificationsRecrutement.PRESELECTION_CADUQUE), anyString());
    }

    @Test
    @DisplayName("Une candidature deja selectionnee n'est pas rendue caduque")
    void neTouchePasUneCandidatureSelectionnee() {
        Preselection preselection = new Preselection("PRE-1", LocalDate.of(2025, 12, 1),
                StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1");
        preselection.valider(LocalDate.of(2026, 1, 1));
        Candidature candidature = new Candidature("CAND-1", LocalDate.of(2025, 11, 1),
                StatutCandidature.SELECTIONNEE, "DIP-1", "PUB-1", List.of());

        when(preselectionRepository.trouverPerimees(any(LocalDate.class)))
                .thenReturn(List.of(preselection));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidature));

        useCase.executer(LocalDate.of(2026, 5, 1));

        assertThat(candidature.getStatutCandidature())
                .isEqualTo(StatutCandidature.SELECTIONNEE);
        verify(candidatureRepository, never()).sauvegarder(any());
    }
}








