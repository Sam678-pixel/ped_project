package fonea.ped.entity.MiseEnStage;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Décrochage déclaré par l'entreprise (RG-47).
 *
 * <p>Seule l'entreprise peut signaler la démission du diplômé, avec un motif
 * du référentiel. L'auteur et le motif sont conservés pour l'audit.</p>
 */
public class Decrochage {

    private String idDecrochage;
    private LocalDate dateDecrochage;
    private String idMiseStage;
    private String idAuteur;
    private String idMotifDecrochage;
    private String motif;

    public Decrochage(String idDecrochage, LocalDate dateDecrochage, String idMiseStage) {
        this(idDecrochage, dateDecrochage, idMiseStage, null, null, null);
    }

    public Decrochage(String idDecrochage, LocalDate dateDecrochage, String idMiseStage,
                      String idAuteur, String idMotifDecrochage, String motif) {
        this.idDecrochage = idDecrochage;
        this.dateDecrochage = dateDecrochage;
        this.idMiseStage = idMiseStage;
        this.idAuteur = idAuteur;
        this.idMotifDecrochage = idMotifDecrochage;
        this.motif = motif;
    }

    public String getIdDecrochage() { return idDecrochage; }
    public LocalDate getDateDecrochage() { return dateDecrochage; }
    public String getIdMiseStage() { return idMiseStage; }
    public String getIdAuteur() { return idAuteur; }
    public String getIdMotifDecrochage() { return idMotifDecrochage; }
    public String getMotif() { return motif; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Decrochage that = (Decrochage) o;
        return Objects.equals(idDecrochage, that.idDecrochage);
    }
    @Override public int hashCode() { return Objects.hash(idDecrochage); }
    @Override public String toString() {
        return "Decrochage{idDecrochage='" + idDecrochage +
                "', dateDecrochage=" + dateDecrochage + "}";
    }
}

