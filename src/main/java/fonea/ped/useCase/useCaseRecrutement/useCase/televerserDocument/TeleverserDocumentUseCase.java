package fonea.ped.useCase.useCaseRecrutement.useCase.televerserDocument;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.DocumentInvalideException;
import fonea.ped.domain.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.domain.recrutement.Document;
import fonea.ped.useCase.useCaseRecrutement.ports.DocumentRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.StockageDocument;
import fonea.ped.useCase.useCaseRecrutement.ports.TypeDocumentRepository;

/**
 * Téléversement d'une pièce justificative avant le dépôt de la candidature
 * (RG-23). Le document est stocké côté serveur puis référencé par son
 * identifiant lors de la postulation.
 */
@Service
@Transactional
public class TeleverserDocumentUseCase {

    private final DocumentRepository documentRepository;
    private final TypeDocumentRepository typeDocumentRepository;
    private final StockageDocument stockageDocument;

    public TeleverserDocumentUseCase(DocumentRepository documentRepository,
                                     TypeDocumentRepository typeDocumentRepository,
                                     StockageDocument stockageDocument) {
        this.documentRepository = documentRepository;
        this.typeDocumentRepository = typeDocumentRepository;
        this.stockageDocument = stockageDocument;
    }

    public Document executer(TeleverserDocumentRequest request) {
        if (request.getIdDiplome() == null || request.getIdDiplome().isBlank()) {
            throw new DocumentInvalideException("Le diplômé est obligatoire.");
        }
        if (request.getIdTypeDocument() == null
                || !typeDocumentRepository.existeParId(request.getIdTypeDocument())) {
            throw new TypeDocumentIntrouvableException(request.getIdTypeDocument());
        }

        String idDocument = documentRepository.prochainId();
        String chemin = stockageDocument.stocker(
                request.getIdDiplome(), idDocument,
                request.getNomFichier(), request.getContenu());

        Document document = new Document(
                idDocument, chemin, request.getIdDiplome(), request.getIdTypeDocument());
        try {
            return documentRepository.sauvegarder(document);
        } catch (RuntimeException e) {
            stockageDocument.supprimer(chemin);
            throw e;
        }
    }
}
