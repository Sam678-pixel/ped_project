package fonea.ped.useCase.useCaseDiplome.useCase.postuler;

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
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.CandidatureDejaExistanteException;
import fonea.ped.domain.exceptions.DocumentIntrouvableException;
import fonea.ped.domain.exceptions.DocumentsIncompletsException;
import fonea.ped.domain.exceptions.OffreNonPublieeException;
import fonea.ped.domain.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Document;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseDiplome.port.DiplomeRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureDocumentRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.DocumentRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.TypeDocumentRepository;

/**
 * Tests du cas d'usage « un diplômé postule à une offre publiée ».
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

    private final PostulerUseCase useCase = new PostulerUseCase(
            candidatureRepository, offreRepository, publicationRepository,
            diplomeRepository, documentRepository, candidatureDocumentRepository,
            typeDocumentRepository);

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
        when(diplomeRepository.existeParId("DIP-1")).thenReturn(true);
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.PUBLIEE, 2, "POS-1", "DOM-1", "CNV-1")));
        when(publicationRepository.trouverActiveParOffre("OFF-1")).thenReturn(Optional.of(
                new Publication("PUB-1", LocalDate.now(), LocalDate.now().plusDays(30),
                        "AGT-1", "OFF-1")));
        when(candidatureRepository.existeParDiplomeEtPublication("DIP-1", "PUB-1"))
                .thenReturn(false);
        when(candidatureRepository.prochainId()).thenReturn("CND-1");

        for (Document document : DOCUMENTS_STOCKES) {
            when(documentRepository.trouverParId(document.getIdDocument()))
                    .thenReturn(Optional.of(document));
            when(typeDocumentRepository.existeParId(document.getIdTypeDocument()))
                    .thenReturn(true);
        }
    }

    @Test
    @DisplayName("Une candidature complète est créée et ses documents rattachés")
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
    }

    @Test
    @DisplayName("Sans pièce d'identité, la candidature est refusée")
    void refuseDesDocumentsIncomplets() {
        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-CV"))))
                .isInstanceOf(DocumentsIncompletsException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un document non téléversé est refusé")
    void refuseUnDocumentIntrouvable() {
        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-INCONNU"))))
                .isInstanceOf(DocumentIntrouvableException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Le document d'un autre diplômé est refusé")
    void refuseLeDocumentDUnAutreDiplome() {
        Document autre = new Document("DOC-AUTRE", "storage/autre.pdf", "DIP-2", "CV");
        when(documentRepository.trouverParId("DOC-AUTRE")).thenReturn(Optional.of(autre));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-AUTRE"))))
                .isInstanceOf(fonea.ped.domain.exceptions.DocumentInvalideException.class);
    }

    @Test
    @DisplayName("Un type de document inconnu est refusé")
    void refuseUnTypeDeDocumentInconnu() {
        Document inconnu = new Document("DOC-TYPE", "storage/type.pdf", "DIP-1", "INCONNU");
        when(documentRepository.trouverParId("DOC-TYPE")).thenReturn(Optional.of(inconnu));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", List.of("DOC-TYPE"))))
                .isInstanceOf(TypeDocumentIntrouvableException.class);
    }

    @Test
    @DisplayName("Une offre non publiée ne peut pas recevoir de candidature")
    void refuseUneOffreNonPubliee() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.BROUILLON, 2, "POS-1", "DOM-1", "CNV-1")));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS)))
                .isInstanceOf(OffreNonPublieeException.class);
    }

    @Test
    @DisplayName("Un diplômé ne peut pas postuler deux fois à la même publication")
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
    @DisplayName("Une offre dont la date de clôture est atteinte est refusée (RG-18)")
    void refuseUneOffreEchue() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(
                new OffresStages("OFF-1", "Stage", "Description", "Bujumbura",
                        6, StatutOffre.PUBLIEE, 2, "POS-1", "DOM-1", "CNV-1",
                        LocalDate.now().minusDays(1), 1, "AG-1", "AG-1", null,
                        null, null, null, null, true)));

        assertThatThrownBy(() -> useCase.executer(
                new PostulerRequest("DIP-1", "OFF-1", IDS_DOCUMENTS)))
                .isInstanceOf(fonea.ped.domain.exceptions.DelaiPostulationDepasseException.class);

        verify(candidatureRepository, never()).sauvegarder(any());
    }
}
