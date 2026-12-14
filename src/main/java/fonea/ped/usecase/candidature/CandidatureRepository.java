package fonea.ped.usecase.candidature;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.CandidatureDocument;
import fonea.ped.entity.recrutement.Document;

/**
 * Port unique de persistance de l'objet métier « candidature ».
 *
 * <p>Regroupe la candidature, les documents qui lui sont rattachés et les
 * pièces jointes ({@code Document}). Les méthodes des sous-objets sont
 * suffixées pour lever toute ambiguïté.
 */
public interface CandidatureRepository {

    // ==================== Candidature ====================

    Candidature sauvegarder(Candidature candidature);

    Optional<Candidature> trouverParId(String idCandidature);

    List<Candidature> trouverToutes();

    long compterToutes();

    List<Candidature> trouverParPublication(String idPublication);

    List<Candidature> candidaturesParDiplome(String idDiplome);

    List<Candidature> trouverParOffre(String idPublication);

    boolean existeParDiplomeEtPublication(String idDiplome, String idPublication);

    boolean existeParId(String idCandidature);

    void supprimer(String idCandidature);

    String prochainId();

    // ==================== CandidatureDocument ====================

    CandidatureDocument sauvegarder(CandidatureDocument liaison);

    List<CandidatureDocument> trouverDocumentsParCandidature(String idCandidature);

    List<CandidatureDocument> trouverCandidaturesParDocument(String idDocument);

    boolean existeDocumentCandidature(String idCandidature, String idDocument);

    void supprimerDocumentCandidature(String idCandidature, String idDocument);

    // ==================== Document ====================

    Document sauvegarder(Document document);

    Optional<Document> trouverDocumentParId(String idDocument);

    List<Document> trouverDocumentsParDiplome(String idDiplome);

    List<Document> trouverDocumentsParType(String idTypeDocument);

    boolean existeDocumentParId(String idDocument);

    /**
     * Remplace le préfixe de répertoire des chemins de documents.
     * Utilisé lorsqu'un répertoire d'offre ou de candidature est renommé.
     *
     * @return le nombre de documents mis à jour
     */
    int remplacerPrefixeChemin(String ancienRepertoire, String nouveauRepertoire);

    void supprimerDocument(String idDocument);

    String prochainIdDocument();
}

