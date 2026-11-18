package fonea.ped.useCase.useCaseRecrutement.useCase.planifierEntretien;

import java.time.LocalDateTime;

/** Planification d'un entretien pour un candidat présélectionné (RG-40). */
public class PlanifierEntretienRequest {

    private final String idPreselection;
    private final LocalDateTime dateHeure;
    private final String idAuteur;

    public PlanifierEntretienRequest(String idPreselection,
                                     LocalDateTime dateHeure,
                                     String idAuteur) {
        this.idPreselection = idPreselection;
        this.dateHeure = dateHeure;
        this.idAuteur = idAuteur;
    }

    public String getIdPreselection() { return idPreselection; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public String getIdAuteur() { return idAuteur; }
}
