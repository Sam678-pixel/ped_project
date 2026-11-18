package fonea.ped.useCase.useCaseDiplome.useCase.postuler;

import java.util.List;

/**
 * Entrée du cas d'usage « postuler ».
 *
 * <p>Les pièces justificatives sont d'abord téléversées via
 * {@code TeleverserDocumentUseCase}. La postulation ne transporte donc que
 * leurs identifiants : le serveur recharge le chemin et le type réels, ce qui
 * empêche un client de forger un chemin de fichier ou un type de document.</p>
 */
public class PostulerRequest {

    private final String idDiplome;
    private final String idOffre;
    private final List<String> idDocuments;

    public PostulerRequest(String idDiplome, String idOffre, List<String> idDocuments) {
        this.idDiplome = idDiplome;
        this.idOffre = idOffre;
        this.idDocuments = idDocuments;
    }

    public String getIdDiplome() { return idDiplome; }
    public String getIdOffre() { return idOffre; }
    public List<String> getIdDocuments() { return idDocuments; }
}
