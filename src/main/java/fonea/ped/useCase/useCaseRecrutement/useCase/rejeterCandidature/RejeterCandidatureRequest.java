package fonea.ped.useCase.useCaseRecrutement.useCase.rejeterCandidature;

/** Entrée du cas d'usage « rejeter une candidature » (RG-23, §1.2). */
public class RejeterCandidatureRequest {

    private final String idCandidature;
    private final String idAuteur;
    private final String motif;

    public RejeterCandidatureRequest(String idCandidature, String idAuteur, String motif) {
        this.idCandidature = idCandidature;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    public String getIdCandidature() { return idCandidature; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }
}
