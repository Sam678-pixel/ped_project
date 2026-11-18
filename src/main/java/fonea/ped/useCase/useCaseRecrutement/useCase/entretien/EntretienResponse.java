package fonea.ped.useCase.useCaseRecrutement.useCase.entretien;

import java.time.LocalDateTime;

import fonea.ped.domain.recrutement.StatutEntretien;

/**
 * Vue métier d'un entretien (RG-40), commune aux trois opérations :
 * planification, report et annulation.
 */
public class EntretienResponse {

    private final String idEntretien;
    private final String idSelection;
    private final String idPreselection;
    private final LocalDateTime dateHeure;
    private final StatutEntretien statutEntretien;
    private final String idAuteur;
    private final String motif;

    public EntretienResponse(String idEntretien, String idSelection,
                             String idPreselection, LocalDateTime dateHeure,
                             StatutEntretien statutEntretien, String idAuteur,
                             String motif) {
        this.idEntretien = idEntretien;
        this.idSelection = idSelection;
        this.idPreselection = idPreselection;
        this.dateHeure = dateHeure;
        this.statutEntretien = statutEntretien;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    public String getIdEntretien() { return idEntretien; }
    public String getIdSelection() { return idSelection; }
    public String getIdPreselection() { return idPreselection; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public StatutEntretien getStatutEntretien() { return statutEntretien; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }
}
