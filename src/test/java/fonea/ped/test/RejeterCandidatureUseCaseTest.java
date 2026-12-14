package fonea.ped.test;

import fonea.ped.usecase.candidature.RejeterCandidatureUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Document;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.candidature.CandidatureRepository;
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

class RejeterCandidatureUseCaseTest {

    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final NotificationsRecrutement notifications = mock(NotificationsRecrutement.class);
    private final RejeterCandidatureUseCase useCase =
            new RejeterCandidatureUseCase(candidatureRepository, notifications);

    private static Candidature candidature(StatutCandidature statut) {
        List<Document> documents = List.of(
                new Document("DOC-CV", "cv.pdf", "D1", "CV"),
                new Document("DOC-ID", "cni.pdf", "D1", "IDENTITE"),
                new Document("DOC-DIP", "diplome.pdf", "D1", "DIPLOME"),
                new Document("DOC-REC", "recepisse.pdf", "D1", "RECEPISSE"),
                new Document("DOC-PHO", "photo.jpg", "D1", "PHOTO"));
        return new Candidature("CND-1", LocalDate.now(), statut, "D1", "PUB-1", documents);
    }

    @Test
    @DisplayName("FONEA rejette une candidature avec auteur, date et motif")
    void rejetteLaCandidature() {
        Candidature candidature = candidature(StatutCandidature.EN_ATTENTE);
        when(candidatureRepository.trouverParId("CND-1"))
                .thenReturn(Optional.of(candidature));
        when(candidatureRepository.sauvegarder(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Candidature resultat = useCase.executer(
                new RejeterCandidatureRequest("CND-1", "AG-1", "Dossier incomplet"));

        assertThat(resultat.getStatutCandidature()).isEqualTo(StatutCandidature.REJETEE);
        assertThat(resultat.getIdAuteurRejet()).isEqualTo("AG-1");
        assertThat(resultat.getMotifRejet()).isEqualTo("Dossier incomplet");
        assertThat(resultat.getDateRejet()).isNotNull();
        verify(candidatureRepository).sauvegarder(candidature);
        verify(notifications).notifierCandidatDeCandidature(
                eq("CND-1"), eq(NotificationsRecrutement.CANDIDATURE_REJETEE), anyString());
    }

    @Test
    @DisplayName("Une candidature introuvable est refusée")
    void refuseCandidatureIntrouvable() {
        when(candidatureRepository.trouverParId("CND-X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new RejeterCandidatureRequest("CND-X", "AG-1", "Motif")))
                .isInstanceOf(CandidatureIntrouvableException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }
}








