package fonea.ped.test;

import fonea.ped.usecase.offres.CloturerOffresUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.ConflitVersionException;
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

/** Tests de la clôture automatique des offres échues (RG-18). */
class CloturerOffresUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final CloturerOffresUseCase useCase = new CloturerOffresUseCase(offreRepository);

    private static OffresStages offreEchue(int version) {
        return new OffresStages(
                "OFF-1", "Stage", "Description", "Bujumbura", 6, StatutOffre.PUBLIEE, 2,
                "POS-1", "DOM-1", "CNV-1", LocalDate.now().minusDays(1), version,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(10), null, null, null, true);
    }

    @Test
    @DisplayName("Les offres échues sont clôturées et leur version mise à jour")
    void clotureLesOffresEchues() {
        OffresStages offre = offreEchue(3);
        when(offreRepository.trouverACloturer(LocalDate.now())).thenReturn(List.of(offre));

        int cloturees = useCase.executer();

        assertThat(cloturees).isEqualTo(1);
        assertThat(offre.getStatutOffre()).isEqualTo(StatutOffre.CLOTUREE);
        verify(offreRepository).mettreAJour(offre, 3);
    }

    @Test
    @DisplayName("Un conflit de version n'interrompt pas le traitement des autres offres")
    void ignoreUnConflitDeVersion() {
        OffresStages offre = offreEchue(1);
        when(offreRepository.trouverACloturer(LocalDate.now())).thenReturn(List.of(offre));
        when(offreRepository.mettreAJour(any(OffresStages.class), anyInt()))
                .thenThrow(new ConflitVersionException("OFF-1", 1, 2));

        int cloturees = useCase.executer();

        assertThat(cloturees).isZero();
        verify(offreRepository).mettreAJour(offre, 1);
    }

    @Test
    @DisplayName("Aucune offre à clôturer : aucun appel d'écriture")
    void rienAFaireSiAucuneOffre() {
        when(offreRepository.trouverACloturer(LocalDate.now())).thenReturn(List.of());

        assertThat(useCase.executer()).isZero();
        verify(offreRepository, never()).mettreAJour(any(), anyInt());
    }
}








