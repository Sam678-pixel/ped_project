package fonea.ped.useCase.useCaseRecrutement.useCase.annulerSelection;

/** Annulation d'une sélection par l'entreprise (RG-28, RG-29). */
public class AnnulerSelectionRequest {

    private final String idSelection;
    private final String idAuteur;
    private final String motif;

    public AnnulerSelectionRequest(String idSelection, String idAuteur, String motif) {
        this.idSelection = idSelection;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    public String getIdSelection() { return idSelection; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }
}
