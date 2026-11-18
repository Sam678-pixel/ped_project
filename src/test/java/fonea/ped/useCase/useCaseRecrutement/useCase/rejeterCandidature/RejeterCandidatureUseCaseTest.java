package fonea.ped.useCase.useCaseRecrutement.useCase.rejeterCandidature;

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

import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Document;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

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
