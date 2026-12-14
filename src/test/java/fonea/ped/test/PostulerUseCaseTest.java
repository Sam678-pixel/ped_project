package fonea.ped.test;

import fonea.ped.usecase.candidature.PostulerUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.exceptions.CandidatureDejaExistanteException;
import fonea.ped.entity.exceptions.DocumentIntrouvableException;
import fonea.ped.entity.exceptions.DocumentsIncompletsException;
import fonea.ped.entity.exceptions.OffreNonPublieeException;
import fonea.ped.entity.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Document;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.StockageOffres;
import fonea.ped.usecase.CandidatureDocumentRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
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

/**
 * Tests du cas d'usage Â« un diplÃ´mÃ© postule Ã  une offre publiÃ©e Â».
 */
class PostulerUseCaseTest {

    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final DiplomeRepository diplomeRepository = mock(DiplomeRepository.class);
    private final DocumentRepository documentRepository = mock(DocumentRepository.class);
    private final CandidatureDocumentRepository candidatureDocumentRepository =
            mock(CandidatureDocumentRepository.class);
    private final TypeDocumentRepository typeDocumentRepository = mock(TypeDocumentRepository.class);
    private final StockageOffres stockageOffres = mock(StockageOffres.class);

    private final PostulerUseCase useCase = new PostulerUseCase(
            candidatureRepository, offreRepository, publicationRepository,
            diplomeRepository, documentRepository, candidatureDocumentRepository,
            typeDocumentRepository, stockageOffres);

    private static final String DOSSIER_PROVISOIRE =
            "storage/offres/stage_OFF-1/habimana_bienaime_DIP-1";
    private static final String DOSSIER_FINAL =
            "storage/offres/stage_OFF-1/habimana_bienaime";

    private static final Diplome DIPLOME = new Diplome(
            "DIP-1", "HABIMANA", "BienaimÃ©", LocalDate.of(2000, 1, 1),
            "M", "Licence", "2024", "Informatique", "USR-1");

    private static final List<Document> DOCUMENTS_STOCKES = List.of(
            new Document("DOC-CV", "storage/cv.pdf", "DIP-1", "CV"),
            new Document("DOC-ID", "storage/identite.pdf", "DIP-1", "IDENTITE"),
            new Document("DOC-DIP", "storage/diplome.pdf", "DIP-1", "DIPLOME"),
            new Document("DOC-REC", "storage/recepisse.pdf", "DIP-1", "RECEPISSE"),
            new Document("DOC-PHO", "storage/photo.jpg", "DIP-1", "PHOTO"));

    private static final List<String> IDS_DOCUMENTS = List.of(
            "DOC-CV", "DOC-ID", "DOC-DIP", "DOC-REC", "DOC-PHO");

    @BeforeEach
    void preparerUneOffrePubliee() {
        when(diplomeRepository.trouverParId("DIP-1")).thenReturn(Optional.of(DIPLOME));
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.PUBLIEE, 2, "POS-1", "DOM-1", "CNV-1")));
        when(publicationRepository.trouverActiveParOffre("OFF-1")).thenReturn(Optional.of(
                new Publication("PUB-1", LocalDate.now(), LocalDate.now().plusDays(30),
                        "AGT-1", "OFF-1")));
        when(candidatureRepository.existeParDiplomeEtPublication("DIP-1", "PUB-1"))
                .thenReturn(false);
        when(candidatureRepository.prochainId()).thenReturn("CND-1");
        when(stockageOffres.cheminDossierCandidatProvisoire(
                "Stage", "OFF-1", "HABIMANA", "BienaimÃ©", "DIP-1"))
                .thenReturn(DOSSIER_PROVISOIRE);
        when(stockageOffres.finaliserDossierCandidature(
                "Stage", "OFF-1", "HABIMANA", "BienaimÃ©", "DIP-1", "CND-1"))
                .thenReturn(DOSSIER_FINAL);

        for (Document document : DOCUMENTS_STOCKES) {
            when(documentRepository.trouverParId(document.getIdDocument()))
                    .thenReturn(Optional.of(document));
            when(typeDocumentRepository.existeParId(document.getIdTypeDocument()))
                    .thenReturn(true);
        }
    }

    @Test
    @DisplayName("Une candidature complÃ¨te est crÃ©Ã©e et ses documents rattachÃ©s")
    void creeUneCandidatureComplete() {
        PostulerResponse reponse = useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS));

        assertThat(reponse.getIdCandidature()).isEqualTo("CND-1");
        assertThat(reponse.getStatutCandidature()).isEqualTo(StatutCandidature.EN_ATTENTE);
        assertThat(reponse.getIdDiplome()).isEqualTo("DIP-1");
        assertThat(reponse.getIdPublication()).isEqualTo("PUB-1");
        assertThat(reponse.getIdDocument()).hasSize(5);

        verify(candidatureRepository).sauvegarder(any(Candidature.class));
        verify(candidatureDocumentRepository, times(5)).sauvegarder(any());
        verify(stockageOffres).finaliserDossierCandidature(
                "Stage", "OFF-1", "HABIMANA", "BienaimÃ©", "DIP-1", "CND-1");
    }

    @Test
    @DisplayName("Les piÃ¨ces du dossier provisoire sont dÃ©placÃ©es vers le dossier final")
    void deplaceLesPiecesVersLeDossierFinal() {
        List<Document> provisoires = List.of(
                new Document("DOC-CV", DOSSIER_PROVISOIRE + "/DOC-CV.pdf", "DIP-1", "CV"),
                new Document("DOC-ID", DOSSIER_PROVISOIRE + "/DOC-ID.pdf", "DIP-1", "IDENTITE"),
                new Document("DOC-DIP", DOSSIER_PROVISOIRE + "/DOC-DIP.pdf", "DIP-1", "DIPLOME"),
                new Document("DOC-REC", DOSSIER_PROVISOIRE + "/DOC-REC.pdf", "DIP-1", "RECEPISSE"),
                new Document("DOC-PHO", DOSSIER_PROVISOIRE + "/DOC-PHO.jpg", "DIP-1", "PHOTO"));
        for (Document document : provisoires) {
            when(documentRepository.trouverParId(document.getIdDocument()))
                    .thenReturn(Optional.of(document));
            when(typeDocumentRepository.existeParId(document.getIdTypeDocument()))
                    .thenReturn(true);
        }
        when(stockageOffres.existe(DOSSIER_PROVISOIRE)).thenReturn(true);

        PostulerResponse reponse = useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS));

        assertThat(reponse.getIdDocument()).allSatisfy(document ->
                assertThat(Path.of(document.getCheminFichier())
                        .startsWith(Path.of(DOSSIER_FINAL))).isTrue());
        verify(documentRepository).remplacerPrefixeChemin(DOSSIER_PROVISOIRE, DOSSIER_FINAL);
    }

    @Test
    @DisplayName("Sans piÃ¨ce d'identitÃ©, la candidature est refusÃ©e")
    void refuseDesDocumentsIncomplets() {
        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-CV"))))
                .isInstanceOf(DocumentsIncompletsException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un document non tÃ©lÃ©versÃ© est refusÃ©")
    void refuseUnDocumentIntrouvable() {
        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-INCONNU"))))
                .isInstanceOf(DocumentIntrouvableException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Le document d'un autre diplÃ´mÃ© est refusÃ©")
    void refuseLeDocumentDUnAutreDiplome() {
        Document autre = new Document("DOC-AUTRE", "storage/autre.pdf", "DIP-2", "CV");
        when(documentRepository.trouverParId("DOC-AUTRE")).thenReturn(Optional.of(autre));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-AUTRE"))))
                .isInstanceOf(fonea.ped.entity.exceptions.DocumentInvalideException.class);
    }

    @Test
    @DisplayName("Un type de document inconnu est refusÃ©")
    void refuseUnTypeDeDocumentInconnu() {
        Document inconnu = new Document("DOC-TYPE", "storage/type.pdf", "DIP-1", "INCONNU");
        when(documentRepository.trouverParId("DOC-TYPE")).thenReturn(Optional.of(inconnu));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-TYPE"))))
                .isInstanceOf(TypeDocumentIntrouvableException.class);
    }

    @Test
    @DisplayName("Une offre non publiÃ©e ne peut pas recevoir de candidature")
    void refuseUneOffreNonPubliee() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.BROUILLON, 2, "POS-1", "DOM-1", "CNV-1")));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS)))
                .isInstanceOf(OffreNonPublieeException.class);
    }

    @Test
    @DisplayName("Un diplÃ´mÃ© ne peut pas postuler deux fois Ã  la mÃªme publication")
    void refuseUneCandidatureEnDouble() {
        when(candidatureRepository.existeParDiplomeEtPublication(anyString(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS)))
                .isInstanceOf(CandidatureDejaExistanteException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une offre suspendue accepte encore les candidatures (RG-10)")
    void accepteUneOffreSuspendue() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.SUSPENDUE, 2, "POS-1", "DOM-1", "CNV-1",
                        LocalDate.now().plusDays(10), 1, "AG-1", "AG-1", null,
                        null, null, null, null, true)));

        PostulerResponse reponse = useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS));

        assertThat(reponse.getStatutCandidature()).isEqualTo(StatutCandidature.EN_ATTENTE);
        verify(candidatureRepository).sauvegarder(any(Candidature.class));
    }

    @Test
    @DisplayName("Une offre dont la date de clÃ´ture est atteinte est refusÃ©e (RG-18)")
    void refuseUneOffreEchue() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.PUBLIEE, 2, "POS-1", "DOM-1", "CNV-1",
                        LocalDate.now().minusDays(1), 1, "AG-1", "AG-1", null,
                        null, null, null, null, true)));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS)))
                .isInstanceOf(fonea.ped.entity.exceptions.DelaiPostulationDepasseException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }
}









