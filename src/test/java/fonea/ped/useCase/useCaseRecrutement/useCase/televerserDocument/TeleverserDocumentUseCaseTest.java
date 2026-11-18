package fonea.ped.useCase.useCaseRecrutement.useCase.televerserDocument;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.domain.recrutement.Document;
import fonea.ped.useCase.useCaseRecrutement.ports.DocumentRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.StockageDocument;
import fonea.ped.useCase.useCaseRecrutement.ports.TypeDocumentRepository;

class TeleverserDocumentUseCaseTest {

    private final DocumentRepository documentRepository = mock(DocumentRepository.class);
    private final TypeDocumentRepository typeDocumentRepository =
            mock(TypeDocumentRepository.class);
    private final StockageDocument stockageDocument = mock(StockageDocument.class);

    private final TeleverserDocumentUseCase useCase = new TeleverserDocumentUseCase(
            documentRepository, typeDocumentRepository, stockageDocument);

    private static final byte[] CONTENU = {'%', 'P', 'D', 'F', '-', '1', '.', '4'};

    @Test
    @DisplayName("Un document valide est stocké puis enregistré")
    void stockeEtEnregistre() {
        when(typeDocumentRepository.existeParId("CV")).thenReturn(true);
        when(documentRepository.prochainId()).thenReturn("DOC-1");
        when(stockageDocument.stocker("DIP-1", "DOC-1", "cv.pdf", CONTENU))
                .thenReturn("storage/candidatures/DIP-1/DOC-1.pdf");
        when(documentRepository.sauvegarder(any(Document.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Document document = useCase.executer(new TeleverserDocumentRequest(
                "DIP-1", "CV", "cv.pdf", CONTENU));

        assertThat(document.getIdDocument()).isEqualTo("DOC-1");
        assertThat(document.getCheminFichier())
                .isEqualTo("storage/candidatures/DIP-1/DOC-1.pdf");
        assertThat(document.getIdDiplome()).isEqualTo("DIP-1");
        assertThat(document.getIdTypeDocument()).isEqualTo("CV");
        verify(documentRepository).sauvegarder(document);
    }

    @Test
    @DisplayName("Un type de document inconnu est refusé")
    void refuseUnTypeInconnu() {
        when(typeDocumentRepository.existeParId("INCONNU")).thenReturn(false);

        assertThatThrownBy(() -> useCase.executer(new TeleverserDocumentRequest(
                "DIP-1", "INCONNU", "fichier.pdf", CONTENU)))
                .isInstanceOf(TypeDocumentIntrouvableException.class);

        verify(stockageDocument, never()).stocker(anyString(), anyString(), anyString(), any());
    }

    @Test
    @DisplayName("Le fichier est supprimé si l'enregistrement échoue")
    void supprimeLeFichierSiEnregistrementEchoue() {
        when(typeDocumentRepository.existeParId("CV")).thenReturn(true);
        when(documentRepository.prochainId()).thenReturn("DOC-2");
        when(stockageDocument.stocker(anyString(), anyString(), anyString(), any()))
                .thenReturn("storage/candidatures/DIP-1/DOC-2.pdf");
        when(documentRepository.sauvegarder(any(Document.class)))
                .thenThrow(new IllegalStateException("base indisponible"));

        assertThatThrownBy(() -> useCase.executer(new TeleverserDocumentRequest(
                "DIP-1", "CV", "cv.pdf", CONTENU)))
                .isInstanceOf(IllegalStateException.class);

        verify(stockageDocument).supprimer("storage/candidatures/DIP-1/DOC-2.pdf");
    }
}
