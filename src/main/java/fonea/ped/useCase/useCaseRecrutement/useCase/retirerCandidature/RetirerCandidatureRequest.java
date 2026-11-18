package fonea.ped.useCase.useCaseRecrutement.useCase.retirerCandidature;

/** Entrée du cas d'usage « retirer sa candidature ou sa sélection » (RG-26). */
public class RetirerCandidatureRequest {

    private final String idCandidature;
    private final String idDiplome;
    private final String motif;

    public RetirerCandidatureRequest(String idCandidature, String idDiplome, String motif) {
        this.idCandidature = idCandidature;
        this.idDiplome = idDiplome;
        this.motif = motif;
    }

    public String getIdCandidature() { return idCandidature; }
    public String getIdDiplome() { return idDiplome; }
    public String getMotif() { return motif; }
}
