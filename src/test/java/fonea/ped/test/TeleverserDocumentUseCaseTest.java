package fonea.ped.test;

import fonea.ped.usecase.offres.TeleverserDocumentUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.entity.recrutement.Document;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.StockageOffres;
import fonea.ped.usecase.DocumentRepository;
import fonea.ped.usecase.parametres.TypeDocumentRepository;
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

class TeleverserDocumentUseCaseTest {

    private final DocumentRepository documentRepository = mock(DocumentRepository.class);
    private final TypeDocumentRepository typeDocumentRepository =
            mock(TypeDocumentRepository.class);
    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final DiplomeRepository diplomeRepository = mock(DiplomeRepository.class);
    private final StockageOffres stockageOffres = mock(StockageOffres.class);

    private final TeleverserDocumentUseCase useCase = new TeleverserDocumentUseCase(
            documentRepository, typeDocumentRepository, offreRepository,
            diplomeRepository, stockageOffres);

    private static final byte[] CONTENU = {'%', 'P', 'D', 'F', '-', '1', '.', '4'};

    private static final String DOSSIER_PROVISOIRE =
            "storage/offres/developpeur_java_OFF-1/habimana_bienaime_DIP-1";

    private static final OffresStages OFFRE = new OffresStages(
            "OFF-1", "DÃ©veloppeur Java", "Description", "Bujumbura", 6,
            StatutOffre.PUBLIEE, 2, "POS-1", "DOM-1", "CNV-1");

    private static final Diplome DIPLOME = new Diplome(
            "DIP-1", "HABIMANA", "BienaimÃ©", LocalDate.of(2000, 1, 1),
            "M", "Licence", "2024", "Informatique", "USR-1");

    @BeforeEach
    void preparerReferences() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(OFFRE));
        when(diplomeRepository.trouverParId("DIP-1")).thenReturn(Optional.of(DIPLOME));
        when(typeDocumentRepository.existeParId("CV")).thenReturn(true);
        when(documentRepository.prochainId()).thenReturn("DOC-1");
        when(stockageOffres.cheminDossierCandidatProvisoire(
                "DÃ©veloppeur Java", "OFF-1", "HABIMANA", "BienaimÃ©", "DIP-1"))
                .thenReturn(DOSSIER_PROVISOIRE);
    }

    @Test
    @DisplayName("Un document valide est stockÃ© dans le dossier provisoire puis enregistrÃ©")
    void stockeEtEnregistre() {
        String chemin = DOSSIER_PROVISOIRE + "/DOC-1.pdf";
        when(stockageOffres.stockerDocument(
                DOSSIER_PROVISOIRE, "DOC-1", "cv.pdf", CONTENU)).thenReturn(chemin);
        when(documentRepository.sauvegarder(any(Document.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Document document = useCase.executer(new TeleverserDocumentRequest(
                "OFF-1", "DIP-1", "CV", "cv.pdf", CONTENU));

        assertThat(document.getIdDocument()).isEqualTo("DOC-1");
        assertThat(document.getCheminFichier()).isEqualTo(chemin);
        assertThat(document.getIdDiplome()).isEqualTo("DIP-1");
        assertThat(document.getIdTypeDocument()).isEqualTo("CV");
        verify(stockageOffres).stockerDocument(
                DOSSIER_PROVISOIRE, "DOC-1", "cv.pdf", CONTENU);
        verify(documentRepository).sauvegarder(document);
    }

    @Test
    @DisplayName("Un type de document inconnu est refusÃ©")
    void refuseUnTypeInconnu() {
        when(typeDocumentRepository.existeParId("INCONNU")).thenReturn(false);

        assertThatThrownBy(() -> useCase.executer(new TeleverserDocumentRequest(
                "OFF-1", "DIP-1", "INCONNU", "fichier.pdf", CONTENU)))
                .isInstanceOf(TypeDocumentIntrouvableException.class);

        verify(stockageOffres, never()).stockerDocument(
                anyString(), anyString(), anyString(), any());
    }

    @Test
    @DisplayName("Une offre inconnue est refusÃ©e")
    void refuseUneOffreInconnue() {
        when(offreRepository.trouverParId("OFF-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(new TeleverserDocumentRequest(
                "OFF-404", "DIP-1", "CV", "cv.pdf", CONTENU)))
                .isInstanceOf(OffreIntrouvableException.class);

        verify(stockageOffres, never()).stockerDocument(
                anyString(), anyString(), anyString(), any());
    }

    @Test
    @DisplayName("Le fichier est supprimÃ© si l'enregistrement Ã©choue")
    void supprimeLeFichierSiEnregistrementEchoue() {
        String chemin = DOSSIER_PROVISOIRE + "/DOC-2.pdf";
        when(stockageOffres.stockerDocument(
                anyString(), anyString(), anyString(), any())).thenReturn(chemin);
        when(documentRepository.sauvegarder(any(Document.class)))
                .thenThrow(new IllegalStateException("base indisponible"));

        assertThatThrownBy(() -> useCase.executer(new TeleverserDocumentRequest(
                "OFF-1", "DIP-1", "CV", "cv.pdf", CONTENU)))
                .isInstanceOf(IllegalStateException.class);

        verify(stockageOffres).supprimerFichier(chemin);
    }
}









