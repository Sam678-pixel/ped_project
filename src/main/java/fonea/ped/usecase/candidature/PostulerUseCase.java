package fonea.ped.usecase.candidature;

import java.time.LocalDate;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.exceptions.AucunDocumentFourniException;
import fonea.ped.entity.exceptions.CandidatureDejaExistanteException;
import fonea.ped.entity.exceptions.DelaiPostulationDepasseException;
import fonea.ped.entity.exceptions.DiplomeIntrouvableException;
import fonea.ped.entity.exceptions.DocumentInvalideException;
import fonea.ped.entity.exceptions.DocumentIntrouvableException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.exceptions.OffreNonPublieeException;
import fonea.ped.entity.exceptions.TypeDocumentIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.CandidatureDocument;
import fonea.ped.entity.recrutement.Document;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.StockageOffres;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.parametres.TypeDocumentRepository;

/**
 * Cas d'usage Â« postuler Â».
 *
 * <p>Corrections apportÃ©es :</p>
 * <ul>
 *   <li>la candidature est <b>crÃ©Ã©e</b> par ce use case (avant, il exigeait une
 *       candidature prÃ©existante qu'aucun autre use case ne crÃ©ait) ;</li>
 *   <li>les documents sont tÃ©lÃ©versÃ©s au prÃ©alable et rattachÃ©s Ã  la
 *       candidature via {@code piece_a_joindre} ;</li>
 *   <li>les contrÃ´les portent sur les documents rÃ©ellement stockÃ©s, pas sur un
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
    private final TypeDocumentRepository typeDocumentRepository;
    private final StockageOffres stockageOffres;

    public PostulerUseCase(CandidatureRepository candidatureRepository,
                           OffreRepository offreRepository,
                           PublicationRepository publicationRepository,
                           DiplomeRepository diplomeRepository,
                           TypeDocumentRepository typeDocumentRepository,
                           StockageOffres stockageOffres) {
        this.candidatureRepository = candidatureRepository;
        this.offreRepository = offreRepository;
        this.publicationRepository = publicationRepository;
        this.diplomeRepository = diplomeRepository;
        this.typeDocumentRepository = typeDocumentRepository;
        this.stockageOffres = stockageOffres;
    }

    public PostulerResponse executer(PostulerRequest request) {

        // 1. VÃ©rifier le diplÃ´mÃ©
        if (request.getIdDiplome() == null) {
            throw new DiplomeIntrouvableException(null);
        }
        Diplome diplome = diplomeRepository.trouverParId(request.getIdDiplome())
                .orElseThrow(() -> new DiplomeIntrouvableException(request.getIdDiplome()));

        // 2. VÃ©rifier l'offre
        OffresStages offre = offreRepository.trouverParId(request.getIdOffre())
                .orElseThrow(() -> new OffreIntrouvableException(request.getIdOffre()));

        // 3. VÃ©rifier que l'offre accepte les candidatures : Publiee et
        //    Suspendue, tant que la date de clÃ´ture n'est pas atteinte (RG-10, RG-18).
        LocalDate aujourdHui = LocalDate.now();
        if (!offre.estPublique()) {
            throw new OffreNonPublieeException(offre.getIdOffre(), offre.getStatutOffre().name());
        }
        if (!offre.estOuverteAuxCandidatures(aujourdHui)) {
            throw new DelaiPostulationDepasseException(
                    offre.getIdOffre(), offre.getDateCloture());
        }

        // 4. VÃ©rifier la publication active + dÃ©lai
        Publication publication = publicationRepository.trouverActiveParOffre(offre.getIdOffre())
                .orElseThrow(() -> new OffreNonPublieeException(
                        offre.getIdOffre(), "AUCUNE PUBLICATION ACTIVE"));

        if (!publication.estActive()) {
            throw new DelaiPostulationDepasseException(
                    offre.getIdOffre(), publication.getDateExpiration());
        }

        // 5. VÃ©rifier doublon
        if (candidatureRepository.existeParDiplomeEtPublication(
                request.getIdDiplome(), publication.getIdPublication())) {
            throw new CandidatureDejaExistanteException(
                    request.getIdDiplome(), offre.getIdOffre());
        }

        // 6. VÃ©rifier les documents tÃ©lÃ©versÃ©s et les rattacher au diplÃ´mÃ©
        List<Document> documentsEnregistres = resoudreDocuments(
                request.getIdDocuments(), request.getIdDiplome());

        // 7. CrÃ©er la candidature
        String idCandidature = candidatureRepository.prochainId();

        // Finaliser le dossier de candidature (RG-61) : le dossier provisoire
        // {nom}_{prenom}_{idDiplome} devient {nom}_{prenom}, ou est suffixÃ©
        // par l'identifiant de candidature en cas d'homonyme.
        String provisoire = stockageOffres.cheminDossierCandidatProvisoire(
                offre.getIntitule(), offre.getIdOffre(),
                diplome.getNom(), diplome.getPrenom(), diplome.getIdDiplome());
        String dossierFinal = stockageOffres.finaliserDossierCandidature(
                offre.getIntitule(), offre.getIdOffre(),
                diplome.getNom(), diplome.getPrenom(),
                diplome.getIdDiplome(), idCandidature);
        candidatureRepository.remplacerPrefixeChemin(provisoire, dossierFinal);
        documentsEnregistres = deplacerChemins(
                documentsEnregistres, provisoire, dossierFinal);

        Candidature candidature = new Candidature(
                idCandidature,
                null,
                StatutCandidature.EN_ATTENTE,
                request.getIdDiplome(),
                publication.getIdPublication(),
                documentsEnregistres
        );

        candidature.deposer();
        candidatureRepository.sauvegarder(candidature);

        // 8. Rattacher les documents Ã  la candidature
        for (Document document : documentsEnregistres) {
            candidatureRepository.sauvegarder(
                    new CandidatureDocument(candidature.getIdCandidature(), document.getIdDocument()));
        }

        // 9. RÃ©ponse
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
                        "Chaque document doit Ãªtre tÃ©lÃ©versÃ© avant le dÃ©pÃ´t de la candidature.");
            }

            Document document = candidatureRepository.trouverDocumentParId(idDocument)
                    .orElseThrow(() -> new DocumentIntrouvableException(idDocument));

            if (!idDiplome.equals(document.getIdDiplome())) {
                throw new DocumentInvalideException(
                        "Le document " + document.getIdDocument()
                                + " n'appartient pas au diplÃ´mÃ© " + idDiplome + ".");
            }
            if (document.getIdTypeDocument() == null
                    || !typeDocumentRepository.existeParId(document.getIdTypeDocument())) {
                throw new TypeDocumentIntrouvableException(document.getIdTypeDocument());
            }

            String type = document.getIdTypeDocument().trim().toUpperCase(Locale.ROOT);
            if (!types.add(type)) {
                throw new DocumentInvalideException(
                        "Un seul document est autorisÃ© par type : " + type + ".");
            }
            resultat.add(document);
        }
        return resultat;
    }

    /** Recalcule les chemins des piÃ¨ces dÃ©placÃ©es avec leur dossier. */
    private List<Document> deplacerChemins(List<Document> documents,
                                           String ancienDossier, String nouveauDossier) {
        Path ancien = Path.of(ancienDossier);
        Path nouveau = Path.of(nouveauDossier);
        List<Document> resultat = new ArrayList<>(documents.size());
        for (Document document : documents) {
            Path chemin = Path.of(document.getCheminFichier());
            if (chemin.startsWith(ancien)) {
                resultat.add(new Document(
                        document.getIdDocument(),
                        nouveau.resolve(ancien.relativize(chemin)).toString(),
                        document.getIdDiplome(),
                        document.getIdTypeDocument()));
            } else {
                resultat.add(document);
            }
        }
        return resultat;
    }
}




