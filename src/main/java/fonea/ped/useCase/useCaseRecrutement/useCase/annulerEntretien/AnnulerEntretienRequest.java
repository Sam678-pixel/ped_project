package fonea.ped.useCase.useCaseRecrutement.useCase.annulerEntretien;

/** Annulation d'un entretien par l'entreprise (RG-29, RG-40). */
public class AnnulerEntretienRequest {

    private final String idEntretien;
    private final String idAuteur;
    private final String motif;

    public AnnulerEntretienRequest(String idEntretien, String idAuteur, String motif) {
        this.idEntretien = idEntretien;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    public String getIdEntretien() { return idEntretien; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }
}
