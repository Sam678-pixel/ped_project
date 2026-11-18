package fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection;

/** Validation de la liste des sélectionnés par l'entreprise (RG-41). */
public class ValiderSelectionRequest {

    private final String idSelection;
    private final String idAuteur;

    public ValiderSelectionRequest(String idSelection, String idAuteur) {
        this.idSelection = idSelection;
        this.idAuteur = idAuteur;
    }

    public String getIdSelection() { return idSelection; }
    public String getIdAuteur() { return idAuteur; }
}
