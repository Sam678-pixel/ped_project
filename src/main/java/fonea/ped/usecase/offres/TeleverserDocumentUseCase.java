package fonea.ped.usecase.offres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.exceptions.DiplomeIntrouvableException;
import fonea.ped.entity.exceptions.DocumentInvalideException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.entity.recrutement.Document;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.StockageOffres;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.parametres.TypeDocumentRepository;

/**
 * TÃ©lÃ©versement d'une piÃ¨ce justificative avant le dÃ©pÃ´t de la candidature
 * (RG-23). Le document est Ã©crit directement dans le dossier provisoire du
 * candidat, sous le rÃ©pertoire de l'offre (RG-61), puis rÃ©fÃ©rencÃ© par son
 * identifiant lors de la postulation.
 */
@Service
@Transactional
public class TeleverserDocumentUseCase {

    private final CandidatureRepository candidatureRepository;
    private final TypeDocumentRepository typeDocumentRepository;
    private final OffreRepository offreRepository;
    private final DiplomeRepository diplomeRepository;
    private final StockageOffres stockageOffres;

    public TeleverserDocumentUseCase(CandidatureRepository candidatureRepository,
                                     TypeDocumentRepository typeDocumentRepository,
                                     OffreRepository offreRepository,
                                     DiplomeRepository diplomeRepository,
                                     StockageOffres stockageOffres) {
        this.candidatureRepository = candidatureRepository;
        this.typeDocumentRepository = typeDocumentRepository;
        this.offreRepository = offreRepository;
        this.diplomeRepository = diplomeRepository;
        this.stockageOffres = stockageOffres;
    }

    public Document executer(TeleverserDocumentRequest request) {
        if (request.getIdDiplome() == null || request.getIdDiplome().isBlank()) {
            throw new DocumentInvalideException("Le diplÃ´mÃ© est obligatoire.");
        }
        if (request.getIdOffre() == null || request.getIdOffre().isBlank()) {
            throw new DocumentInvalideException("L'offre est obligatoire.");
        }
        if (request.getIdTypeDocument() == null
                || !typeDocumentRepository.existeParId(request.getIdTypeDocument())) {
            throw new TypeDocumentIntrouvableException(request.getIdTypeDocument());
        }

        Diplome diplome = diplomeRepository.trouverParId(request.getIdDiplome())
                .orElseThrow(() -> new DiplomeIntrouvableException(request.getIdDiplome()));
        OffresStages offre = offreRepository.trouverParId(request.getIdOffre())
                .orElseThrow(() -> new OffreIntrouvableException(request.getIdOffre()));

        String idDocument = candidatureRepository.prochainIdDocument();
        String dossier = stockageOffres.cheminDossierCandidatProvisoire(
                offre.getIntitule(), offre.getIdOffre(),
                diplome.getNom(), diplome.getPrenom(), diplome.getIdDiplome());
        String chemin = stockageOffres.stockerDocument(
                dossier, idDocument, request.getNomFichier(), request.getContenu());

        Document document = new Document(
                idDocument, chemin, request.getIdDiplome(), request.getIdTypeDocument());
        try {
            return candidatureRepository.sauvegarder(document);
        } catch (RuntimeException e) {
            stockageOffres.supprimerFichier(chemin);
            throw e;
        }
    }
}




