package fonea.ped.entity.recrutement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import fonea.ped.entity.exceptions.AuteurDecisionObligatoireException;
import fonea.ped.entity.exceptions.MotifCandidatureObligatoireException;
import fonea.ped.entity.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.entity.exceptions.SelectionNonAnnulableException;

/**
 * Sélection d'un candidat présélectionné par l'entreprise (RG-39 à RG-41).
 *
 * <p>Une sélection est d'abord créée {@code EN_ATTENTE} lors de la
 * planification de l'entretien, puis confirmée en {@code SELECTIONNEE} par
 * l'entreprise après l'entretien. L'annulation conserve l'auteur, la date et
 * le motif (RG-28, RG-29).</p>
 */
public class Selection {

    private String idSelection;
    private LocalDate dateSelection;
    private StatutCandidature statutSelection;
    private String idPreselection;

    private String idAuteurAnnulation;
    private LocalDateTime dateAnnulation;
    private String motifAnnulation;

    public Selection(String idSelection, LocalDate dateSelection,
                     StatutCandidature statutSelection, String idPreselection) {
        this(idSelection, dateSelection, statutSelection, idPreselection,
                null, null, null);
    }

    public Selection(String idSelection, LocalDate dateSelection,
                     StatutCandidature statutSelection, String idPreselection,
                     String idAuteurAnnulation, LocalDateTime dateAnnulation,
                     String motifAnnulation) {
        this.idSelection = idSelection;
        this.dateSelection = dateSelection;
        this.statutSelection = statutSelection != null
                ? statutSelection : StatutCandidature.EN_ATTENTE;
        this.idPreselection = idPreselection;
        this.idAuteurAnnulation = idAuteurAnnulation;
        this.dateAnnulation = dateAnnulation;
        this.motifAnnulation = motifAnnulation;
    }

    /**
     * Confirmation de la sélection après l'entretien (RG-39, RG-41) : la date
     * de la décision est enregistrée.
     */
    public void confirmer() {
        if (statutSelection == StatutCandidature.ANNULEE) {
            throw new SelectionDejaAnnuleeException(idSelection);
        }
        if (statutSelection == StatutCandidature.REJETEE) {
            throw new IllegalStateException("Impossible de confirmer une sélection annulée.");
        }
        if (statutSelection == StatutCandidature.SELECTIONNEE) {
            throw new IllegalStateException("La sélection est déjà confirmée.");
        }
        this.statutSelection = StatutCandidature.SELECTIONNEE;
        this.dateSelection = LocalDate.now();
    }

    public void changerStatut(StatutCandidature nouveauStatut) {
        if (nouveauStatut == null ) {
            throw new IllegalArgumentException("Le nouveau statut ne peut pas être null.");
        }
        this.statutSelection = nouveauStatut;
    }

    /**
     * Caducité prononcée par le système lorsque le diplômé est mis en stage
     * ailleurs (RG-44). L'auteur, la date et le motif sont conservés (RG-29).
     */
    public void marquerCaduque(String motif) {
        if (statutSelection == StatutCandidature.CADUQUE) {
            throw new SelectionDejaAnnuleeException(idSelection);
        }
        if (statutSelection != StatutCandidature.EN_ATTENTE
                && statutSelection != StatutCandidature.SELECTIONNEE) {
            throw new SelectionNonAnnulableException(
                    idSelection, "le statut courant est " + statutSelection + ".");
        }
        exigerMotif(motif);
        this.idAuteurAnnulation = Candidature.AUTEUR_SYSTEME;
        this.dateAnnulation = LocalDateTime.now();
        this.motifAnnulation = motif.trim();
        this.statutSelection = StatutCandidature.CADUQUE;
    }

    /**
     * Annulation par l'entreprise (RG-28) : l'auteur, la date et le motif sont
     * conservés (RG-29). Une sélection déjà annulée ne peut pas l'être deux
     * fois.
     */
    public void annuler(String idAuteur, LocalDateTime date, String motif) {
        if (statutSelection == StatutCandidature.ANNULEE) {
            throw new SelectionDejaAnnuleeException(idSelection);
        }
        if (statutSelection != StatutCandidature.EN_ATTENTE
                && statutSelection != StatutCandidature.SELECTIONNEE) {
            throw new SelectionNonAnnulableException(
                    idSelection, "le statut courant est " + statutSelection + ".");
        }
        exigerAuteur(idAuteur);
        exigerMotif(motif);
        this.idAuteurAnnulation = idAuteur.trim();
        this.dateAnnulation = date != null ? date : LocalDateTime.now();
        this.motifAnnulation = motif.trim();
        this.statutSelection = StatutCandidature.ANNULEE;
    }

    public boolean estValidee() { return this.statutSelection == StatutCandidature.SELECTIONNEE; }

    public boolean estEnAttente() { return this.statutSelection == StatutCandidature.EN_ATTENTE; }

    public boolean estAnnulee() { return this.statutSelection == StatutCandidature.ANNULEE; }

    private static void exigerAuteur(String idAuteur) {
        if (idAuteur == null || idAuteur.isBlank()) {
            throw new AuteurDecisionObligatoireException();
        }
    }

    private static void exigerMotif(String motif) {
        if (motif == null || motif.isBlank()) {
            throw new MotifCandidatureObligatoireException();
        }
    }

    public String getIdSelection() { return idSelection; }
    public LocalDate getDateSelection() { return dateSelection; }
    public StatutCandidature getStatutSelection() { return statutSelection; }
    public String getIdPreselection() { return idPreselection; }
    public String getIdAuteurAnnulation() { return idAuteurAnnulation; }
    public LocalDateTime getDateAnnulation() { return dateAnnulation; }
    public String getMotifAnnulation() { return motifAnnulation; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Selection that = (Selection) o;
        return Objects.equals(idSelection, that.idSelection);
    }
    @Override public int hashCode() { return Objects.hash(idSelection); }
    @Override public String toString() {
        return "Selection{idSelection='" + idSelection +
                "', statut='" + statutSelection + "'}";
    }
}

