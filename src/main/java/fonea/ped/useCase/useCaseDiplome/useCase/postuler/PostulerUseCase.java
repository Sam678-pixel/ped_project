package fonea.ped.useCase.useCaseDiplome.useCase.postuler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.exceptions.AucunDocumentFourniException;
import fonea.ped.domain.exceptions.CandidatureDejaExistanteException;
import fonea.ped.domain.exceptions.DelaiPostulationDepasseException;
import fonea.ped.domain.exceptions.DiplomeIntrouvableException;
import fonea.ped.domain.exceptions.DocumentInvalideException;
import fonea.ped.domain.exceptions.DocumentIntrouvableException;
import fonea.ped.domain.exceptions.OffreIntrouvableException;
import fonea.ped.domain.exceptions.OffreNonPublieeException;
import fonea.ped.domain.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.CandidatureDocument;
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
 * Cas d'usage « postuler ».
 *
 * <p>Corrections apportées :</p>
 * <ul>
 *   <li>la candidature est <b>créée</b> par ce use case (avant, il exigeait une
 *       candidature préexistante qu'aucun autre use case ne créait) ;</li>
 *   <li>les documents sont téléversés au préalable et rattachés à la
 *       candidature via {@code piece_a_joindre} ;</li>
 *   <li>les contrôles portent sur les documents réellement stockés, pas sur un
 *       chemin fourni par le client.</li>
 * </ul>
 */
@Service
@Transactional
public class PostulerUseCase {

    private final CandidatureRepository candidatureRepository;
    private final OffreRepository offreRepository;
    private final PublicationRepository publicationRepository;
    private final DiplomeRepository diplomeRepository;
    private final DocumentRepository documentRepository;
    private final CandidatureDocumentRepository candidatureDocumentRepository;
    private final TypeDocumentRepository typeDocumentRepository;

    public PostulerUseCase(CandidatureRepository candidatureRepository,
                           OffreRepository offreRepository,
                           PublicationRepository publicationRepository,
                           DiplomeRepository diplomeRepository,
                           DocumentRepository documentRepository,
                           CandidatureDocumentRepository candidatureDocumentRepository,
                           TypeDocumentRepository typeDocumentRepository) {
        this.candidatureRepository = candidatureRepository;
        this.offreRepository = offreRepository;
        this.publicationRepository = publicationRepository;
        this.diplomeRepository = diplomeRepository;
        this.documentRepository = documentRepository;
        this.candidatureDocumentRepository = candidatureDocumentRepository;
        this.typeDocumentRepository = typeDocumentRepository;
    }

    public PostulerResponse executer(PostulerRequest request) {

        // 1. Vérifier le diplômé
        if (request.getIdDiplome() == null || !diplomeRepository.existeParId(request.getIdDiplome())) {
            throw new DiplomeIntrouvableException(request.getIdDiplome());
        }

        // 2. Vérifier l'offre
        OffresStages offre = offreRepository.trouverParId(request.getIdOffre())
                .orElseThrow(() -> new OffreIntrouvableException(request.getIdOffre()));

        // 3. Vérifier que l'offre accepte les candidatures : Publiee et
        //    Suspendue, tant que la date de clôture n'est pas atteinte (RG-10, RG-18).
        LocalDate aujourdHui = LocalDate.now();
        if (!offre.estPublique()) {
            throw new OffreNonPublieeException(offre.getIdOffre(), offre.getStatutOffre().name());
        }
        if (!offre.estOuverteAuxCandidatures(aujourdHui)) {
            throw new DelaiPostulationDepasseException(
                    offre.getIdOffre(), offre.getDateCloture());
        }

        // 4. Vérifier la publication active + délai
        Publication publication = publicationRepository.trouverActiveParOffre(offre.getIdOffre())
                .orElseThrow(() -> new OffreNonPublieeException(
                        offre.getIdOffre(), "AUCUNE PUBLICATION ACTIVE"));

        if (!publication.estActive()) {
            throw new DelaiPostulationDepasseException(
                    offre.getIdOffre(), publication.getDateExpiration());
        }

        // 5. Vérifier doublon
        if (candidatureRepository.existeParDiplomeEtPublication(
                request.getIdDiplome(), publication.getIdPublication())) {
            throw new CandidatureDejaExistanteException(
                    request.getIdDiplome(), offre.getIdOffre());
        }

        // 6. Vérifier les documents téléversés et les rattacher au diplômé
        List<Document> documentsEnregistres = resoudreDocuments(
                request.getIdDocuments(), request.getIdDiplome());

        // 7. Créer la candidature
        Candidature candidature = new Candidature(
                candidatureRepository.prochainId(),
                null,
                StatutCandidature.EN_ATTENTE,
                request.getIdDiplome(),
                publication.getIdPublication(),
                documentsEnregistres
        );

        candidature.deposer();
        candidatureRepository.sauvegarder(candidature);

        // 8. Rattacher les documents à la candidature
        for (Document document : documentsEnregistres) {
            candidatureDocumentRepository.sauvegarder(
                    new CandidatureDocument(candidature.getIdCandidature(), document.getIdDocument()));
        }

        // 9. Réponse
        return new PostulerResponse(
                candidature.getIdCandidature(),
                candidature.getDateDepot(),
                candidature.getStatutCandidature(),
                candidature.getIdDiplome(),
                candidature.getIdPublication(),
                documentsEnregistres
        );
    }

    private List<Document> resoudreDocuments(List<String> idDocuments, String idDiplome) {
        if (idDocuments == null || idDocuments.isEmpty()) {
            throw new AucunDocumentFourniException();
        }

        List<Document> resultat = new ArrayList<>(idDocuments.size());
        Set<String> types = new HashSet<>();
        for (String idDocument : idDocuments) {
            if (idDocument == null || idDocument.isBlank()) {
                throw new DocumentInvalideException(
                        "Chaque document doit être téléversé avant le dépôt de la candidature.");
            }

            Document document = documentRepository.trouverParId(idDocument)
                    .orElseThrow(() -> new DocumentIntrouvableException(idDocument));

            if (!idDiplome.equals(document.getIdDiplome())) {
                throw new DocumentInvalideException(
                        "Le document " + document.getIdDocument()
                                + " n'appartient pas au diplômé " + idDiplome + ".");
            }
            if (document.getIdTypeDocument() == null
                    || !typeDocumentRepository.existeParId(document.getIdTypeDocument())) {
                throw new TypeDocumentIntrouvableException(document.getIdTypeDocument());
            }

            String type = document.getIdTypeDocument().trim().toUpperCase(Locale.ROOT);
            if (!types.add(type)) {
                throw new DocumentInvalideException(
                        "Un seul document est autorisé par type : " + type + ".");
            }
            resultat.add(document);
        }
        return resultat;
    }
}
