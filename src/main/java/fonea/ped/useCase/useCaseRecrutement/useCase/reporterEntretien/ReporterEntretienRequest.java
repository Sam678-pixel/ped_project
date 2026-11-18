package fonea.ped.useCase.useCaseRecrutement.useCase.reporterEntretien;

import java.time.LocalDateTime;

/** Report d'un entretien : nouveau jour et nouvelle heure (RG-40). */
public class ReporterEntretienRequest {

    private final String idEntretien;
    private final LocalDateTime dateHeure;
    private final String idAuteur;
    private final String motif;

    public ReporterEntretienRequest(String idEntretien, LocalDateTime dateHeure,
                                    String idAuteur, String motif) {
        this.idEntretien = idEntretien;
        this.dateHeure = dateHeure;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    public String getIdEntretien() { return idEntretien; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }
}
