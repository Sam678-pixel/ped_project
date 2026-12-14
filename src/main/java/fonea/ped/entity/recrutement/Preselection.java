package fonea.ped.entity.recrutement;

import java.time.LocalDate;
import java.util.Objects;

import fonea.ped.entity.exceptions.TransitionCandidatureImpossibleException;

/**
 * Décision de présélection d'une candidature (RG-30 à RG-38).
 *
 * <p>Une présélection est validée par le responsable de présélection ; à partir
 * de cette validation, la liste reste utilisable pendant trois mois.</p>
 */
public class Preselection {

    public static final int DUREE_VALIDITE_MOIS = 3;

    private String idPreselection;
    private LocalDate datePreselection;
    private StatutCandidature statutPreselection;
    private String idAgent;
    private String idCandidature;
    private String idLot;
    private LocalDate dateValidation;
    private LocalDate dateFinValidite;

    public Preselection(String idPreselection, LocalDate datePreselection,
                        StatutCandidature statutPreselection, String idAgent,
                        String idCandidature) {
        this(idPreselection, datePreselection, statutPreselection, idAgent,
                idCandidature, null, null, null);
    }

    public Preselection(String idPreselection, LocalDate datePreselection,
                        StatutCandidature statutPreselection, String idAgent,
                        String idCandidature, String idLot,
                        LocalDate dateValidation, LocalDate dateFinValidite) {
        this.idPreselection = idPreselection;
        this.datePreselection = datePreselection;
        this.statutPreselection = statutPreselection != null
                ? statutPreselection : StatutCandidature.EN_ATTENTE;
        this.idAgent = idAgent;
        this.idCandidature = idCandidature;
        this.idLot = idLot;
        this.dateValidation = dateValidation;
        this.dateFinValidite = dateFinValidite;
    }

    public void changerStatut(StatutCandidature nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut ne peut pas être null.");
        }
        this.statutPreselection = nouveauStatut;
    }

    /** Rattache la décision au lot traité par l'agent (RG-31, RG-33). */
    public void affecterAuLot(String idLot) {
        if (idLot == null || idLot.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du lot est obligatoire.");
        }
        this.idLot = idLot;
    }

    /**
     * Validation de la présélection par le responsable (RG-34, RG-37, RG-38).
     * La date de fin de validité est fixée à trois mois.
     */
    public void valider(LocalDate dateValidation) {
        if (statutPreselection != StatutCandidature.PRESELECTIONNEE) {
            throw new TransitionCandidatureImpossibleException(
                    "Seule une présélection positive peut être validée.");
        }
        if (dateValidation == null) {
            throw new IllegalArgumentException(
                    "La date de validation de la présélection est obligatoire.");
        }
        this.dateValidation = dateValidation;
        this.dateFinValidite = dateValidation.plusMonths(DUREE_VALIDITE_MOIS);
    }

    public boolean estValidee() {
        return dateValidation != null;
    }

    /** Vrai si la liste n'est plus utilisable à la date donnée (RG-37/RG-38). */
    public boolean estPerimee(LocalDate date) {
        return dateValidation != null
                && dateFinValidite != null
                && !dateFinValidite.isAfter(date)
                && statutPreselection == StatutCandidature.PRESELECTIONNEE;
    }

    /**
     * Caducité prononcée par le système : expiration des trois mois (RG-38) ou
     * mise en stage du diplômé dans une autre entreprise (RG-44).
     */
    public void marquerCaduque() {
        if (statutPreselection != StatutCandidature.PRESELECTIONNEE
                && statutPreselection != StatutCandidature.SELECTIONNEE) {
            throw new TransitionCandidatureImpossibleException(
                    "Seule une présélection encore active peut devenir caduque.");
        }
        this.statutPreselection = StatutCandidature.CADUQUE;
    }

    public String getIdPreselection() { return idPreselection; }
    public LocalDate getDatePreselection() { return datePreselection; }
    public StatutCandidature getStatutPreselection() { return statutPreselection; }
    public StatutCandidature getStatut() { return statutPreselection; }
    public String getIdAgent() { return idAgent; }
    public String getIdCandidature() { return idCandidature; }
    public String getIdLot() { return idLot; }
    public LocalDate getDateValidation() { return dateValidation; }
    public LocalDate getDateFinValidite() { return dateFinValidite; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Preselection that = (Preselection) o;
        return Objects.equals(idPreselection, that.idPreselection);
    }

    @Override public int hashCode() { return Objects.hash(idPreselection); }

    @Override public String toString() {
        return "Preselection{idPreselection='" + idPreselection +
                "', statut='" + statutPreselection + "'}";
    }
}

