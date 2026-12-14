package fonea.ped.entity.convention.model;

import java.time.LocalDate;
import java.util.Objects;

public class Convention {

    private String idConvention;
    private LocalDate dateEffet;
    private Double tauxFonea;
    private Double tauxEntreprise;
    private StatutConvention statutConvention;
    private TypeConvention typeConvention;
    private String idEntreprise;
    private String cheminPdf;
    private String hashPdf;

    public Convention(String idConvention, LocalDate dateEffet, Double tauxFonea, Double tauxEntreprise,
                      StatutConvention statutConvention, TypeConvention typeConvention, String idEntreprise,
                      String cheminPdf, String hashPdf) {
        this.idConvention = idConvention;
        this.dateEffet = dateEffet;
        this.tauxFonea = tauxFonea;
        this.tauxEntreprise = tauxEntreprise;
        this.statutConvention = statutConvention != null ? statutConvention : StatutConvention.ACTIVE;
        this.typeConvention = typeConvention;
        this.idEntreprise = idEntreprise;
        this.cheminPdf = cheminPdf;
        this.hashPdf = hashPdf;
    }

    public void activer() {
        if (statutConvention == StatutConvention.RESILIEE) {
            throw new IllegalStateException("Impossible d'activer une convention résiliée.");
        }
        this.statutConvention = StatutConvention.ACTIVE;
    }

    public void changerStatut(StatutConvention nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut ne peut pas être null.");
        }
        this.statutConvention = nouveauStatut;
    }

    public boolean estActive() {
        return statutConvention == StatutConvention.ACTIVE;
    }

    public Resiliation resilier(String idResiliation, MotifResiliation motif, String initiateur) {
        return resilier(idResiliation, motif, initiateur, null);
    }

    public Resiliation resilier(String idResiliation, MotifResiliation motif,
                                String initiateur, String precision) {
        if (statutConvention == StatutConvention.RESILIEE) {
            throw new IllegalStateException("La convention est déjà résiliée.");
        }
        if (motif == null) {
            throw new IllegalArgumentException("Le motif de résiliation est obligatoire.");
        }
        if (initiateur == null || initiateur.isBlank()) {
            throw new IllegalArgumentException("L'initiateur est obligatoire.");
        }

        this.statutConvention = StatutConvention.RESILIEE;

        return new Resiliation(
                idResiliation,
                LocalDate.now(),
                initiateur,
                this.idConvention,
                motif,
                precision
        );
    }

    public String getIdConvention() { return idConvention; }
    public LocalDate getDateEffet() { return dateEffet; }
    public Double getTauxFonea() { return tauxFonea; }
    public Double getTauxEntreprise() { return tauxEntreprise; }
    public StatutConvention getStatutConvention() { return statutConvention; }
    public TypeConvention getTypeConvention() { return typeConvention; }
    public String getIdEntreprise() { return idEntreprise; }
    public String getCheminPdf() { return cheminPdf; }
    public String getHashPdf() { return hashPdf; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Convention that = (Convention) o;
        return Objects.equals(idConvention, that.idConvention);
    }
    @Override public int hashCode() { return Objects.hash(idConvention); }
    @Override public String toString() {
        return "Convention{idConvention='" + idConvention +
                "', dateEffet=" + dateEffet + ", statutConvention='" + statutConvention + "'}";
    }
}

