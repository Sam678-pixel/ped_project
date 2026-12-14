package fonea.ped.entity.Offres;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Trace de publication d'une offre.
 *
 * <p>La date de clôture est portée par {@link OffresStages#getDateCloture()} :
 * {@code dateExpiration} n'est conservée que pour rester compatible avec le
 * schéma existant et reste synchronisée avec la date de clôture de l'offre.</p>
 */
public class Publication {

    private String idPublication;
    private LocalDate datePublication;
    private LocalDate dateExpiration;
    private String idAgent;
    private String idOffre;

    public Publication(String idPublication, LocalDate datePublication,
                       LocalDate dateExpiration, String idAgent, String idOffre) {
        this.idPublication = idPublication;
        this.datePublication = datePublication;
        this.dateExpiration = dateExpiration;
        this.idAgent = idAgent;
        this.idOffre = idOffre;
    }

    public void expirer() { this.dateExpiration = LocalDate.now(); }

    public boolean estActive() {
        return dateExpiration != null && dateExpiration.isAfter(LocalDate.now());
    }

    /**
     * Réaligne la trace de publication sur la date de clôture de l'offre.
     * Il n'existe plus de « prolongation » autonome (RG-18) : la date se
     * modifie sur l'offre, en passant par Suspendue.
     */
    public void replanifier(LocalDate nouvelleDateCloture) {
        if (nouvelleDateCloture == null) {
            throw new IllegalArgumentException("La date de clôture ne peut pas être null.");
        }
        this.dateExpiration = nouvelleDateCloture;
    }

    public String getIdPublication() { return idPublication; }
    public LocalDate getDatePublication() { return datePublication; }
    public LocalDate getDateExpiration() { return dateExpiration; }
    public String getIdAgent() { return idAgent; }
    public String getIdOffre() { return idOffre; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Publication that = (Publication) o;
        return Objects.equals(idPublication, that.idPublication);
    }
    @Override public int hashCode() { return Objects.hash(idPublication); }
    @Override public String toString() {
        return "Publication{idPublication='" + idPublication +
                "', dateExpiration=" + dateExpiration + "}";
    }
}

