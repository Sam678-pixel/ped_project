package fonea.ped.entity.Offres;

import java.time.LocalDateTime;
import java.util.Objects;

/** Image de la galerie d'une offre (RG-12) : 5 au maximum, ordre d'ajout. */
public class OffreImage {

    private String idImage;
    private String chemin;
    private LocalDateTime dateAjout;
    private int ordre;
    private String idOffre;

    public OffreImage(String idImage, String chemin, LocalDateTime dateAjout,
                      int ordre, String idOffre) {
        if (idOffre == null || idOffre.isBlank()) {
            throw new IllegalArgumentException("L'offre de l'image est obligatoire.");
        }
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException("Le chemin de l'image est obligatoire.");
        }
        this.idImage = idImage;
        this.chemin = chemin;
        this.dateAjout = dateAjout;
        this.ordre = ordre;
        this.idOffre = idOffre;
    }

    public String getIdImage() { return idImage; }
    public String getChemin() { return chemin; }
    public LocalDateTime getDateAjout() { return dateAjout; }
    public int getOrdre() { return ordre; }
    public String getIdOffre() { return idOffre; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OffreImage that = (OffreImage) o;
        return Objects.equals(idImage, that.idImage);
    }
    @Override public int hashCode() { return Objects.hash(idImage); }
    @Override public String toString() {
        return "OffreImage{idImage='" + idImage + "', ordre=" + ordre + "}";
    }
}

