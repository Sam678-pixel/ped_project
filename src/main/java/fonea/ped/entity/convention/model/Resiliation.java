package fonea.ped.entity.convention.model;

import java.time.LocalDate;
import java.util.Objects;

public class Resiliation {

    private String idResiliation;
    private LocalDate dateResiliation;
    private String initiateur;
    private String idConvention;
    private MotifResiliation motifResiliation;
    private String precision;

    public Resiliation(String idResiliation, LocalDate dateResiliation,
                       String initiateur, String idConvention,
                       MotifResiliation motifResiliation, String precision) {
        this.idResiliation = idResiliation;
        this.dateResiliation = dateResiliation;
        this.initiateur = initiateur;
        this.idConvention = idConvention;
        this.motifResiliation = motifResiliation;
        this.precision = precision;
    }

    public Resiliation(String idResiliation, LocalDate dateResiliation,
                       String initiateur, String idConvention,
                       MotifResiliation motifResiliation) {
        this(idResiliation, dateResiliation, initiateur, idConvention, motifResiliation, null);
    }

    public Resiliation(String idResiliation, LocalDate dateResiliation,
                       String initiateur, String idConvention) {
        this(idResiliation, dateResiliation, initiateur, idConvention, null, null);
    }

    public String getIdResiliation() { return idResiliation; }
    public LocalDate getDateResiliation() { return dateResiliation; }
    public String getInitiateur() { return initiateur; }
    public String getIdConvention() { return idConvention; }
    public MotifResiliation getMotifResiliation() { return motifResiliation; }
    public String getPrecision() { return precision; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Resiliation that = (Resiliation) o;
        return Objects.equals(idResiliation, that.idResiliation);
    }
    @Override public int hashCode() { return Objects.hash(idResiliation); }
    @Override public String toString() {
        return "Resiliation{idResiliation='" + idResiliation +
                "', dateResiliation=" + dateResiliation +
                "', initiateur='" + initiateur + "'}";
    }
}

