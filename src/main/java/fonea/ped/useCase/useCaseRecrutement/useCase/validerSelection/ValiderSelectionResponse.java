package fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection;

import java.time.LocalDate;

import fonea.ped.domain.recrutement.StatutCandidature;

/** Résultat de la validation d'une sélection (RG-41). */
public class ValiderSelectionResponse {

    private final String idSelection;
    private final LocalDate dateSelection;
    private final StatutCandidature statutSelection;
    private final String idPreselection;
    private final String idCandidature;

    public ValiderSelectionResponse(String idSelection, LocalDate dateSelection,
                                    StatutCandidature statutSelection,
                                    String idPreselection, String idCandidature) {
        this.idSelection = idSelection;
        this.dateSelection = dateSelection;
        this.statutSelection = statutSelection;
        this.idPreselection = idPreselection;
        this.idCandidature = idCandidature;
    }

    public String getIdSelection() { return idSelection; }
    public LocalDate getDateSelection() { return dateSelection; }
    public StatutCandidature getStatutSelection() { return statutSelection; }
    public String getIdPreselection() { return idPreselection; }
    public String getIdCandidature() { return idCandidature; }
}
