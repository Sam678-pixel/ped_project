package fonea.ped.entity.MiseEnStage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import fonea.ped.entity.exceptions.AuteurDecisionObligatoireException;
import fonea.ped.entity.exceptions.DureeStageDepasseeException;
import fonea.ped.entity.exceptions.MiseEnStageDejaAnnuleeException;
import fonea.ped.entity.exceptions.MiseEnStageNonAnnulableException;
import fonea.ped.entity.exceptions.MotifCandidatureObligatoireException;

/**
 * Mise en stage d'un candidat sélectionné (RG-43 à RG-49).
 *
 * <p>Une mise en stage est créée directement {@code EN_COURS} et ne dure pas
 * plus de trois mois par période. Elle peut être renouvelée une seule fois, puis
 * annulée par un responsable FONEA en conservant l'auteur, la date et le motif
 * (RG-28, RG-29).</p>
 */
public class MiseEnStage {

    /** Durée maximale d'une période de stage (RG-46, RG-49). */
    public static final int DUREE_MAX_MOIS = 3;

    private String idMiseStage;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutStage statutStage;
    private String idSelection;
    private String idEntreprise;

    private String idAuteurAnnulation;
    private LocalDateTime dateAnnulation;
    private String motifAnnulation;

    /**
     * Vrai lorsque le stage s'est terminé sans insertion effective (contrat
     * accepté) : le stage est alors « enregistré comme tel » (RG-52).
     */
    private boolean sansInsertion;

    public MiseEnStage(String idMiseStage, LocalDate dateDebut, LocalDate dateFin,
                       StatutStage statutStage, String idSelection, String idEntreprise) {
        this(idMiseStage, dateDebut, dateFin, statutStage, idSelection, idEntreprise,
                null, null, null, false);
    }

    public MiseEnStage(String idMiseStage, LocalDate dateDebut, LocalDate dateFin,
                       StatutStage statutStage, String idSelection, String idEntreprise,
                       String idAuteurAnnulation, LocalDateTime dateAnnulation,
                       String motifAnnulation) {
        this(idMiseStage, dateDebut, dateFin, statutStage, idSelection, idEntreprise,
                idAuteurAnnulation, dateAnnulation, motifAnnulation, false);
    }

    public MiseEnStage(String idMiseStage, LocalDate dateDebut, LocalDate dateFin,
                       StatutStage statutStage, String idSelection, String idEntreprise,
                       String idAuteurAnnulation, LocalDateTime dateAnnulation,
                       String motifAnnulation, boolean sansInsertion) {
        this.idMiseStage = idMiseStage;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statutStage = statutStage != null ? statutStage : StatutStage.EN_COURS;
        this.idSelection = idSelection;
        this.idEntreprise = idEntreprise;
        this.idAuteurAnnulation = idAuteurAnnulation;
        this.dateAnnulation = dateAnnulation;
        this.motifAnnulation = motifAnnulation;
        this.sansInsertion = sansInsertion;
    }

    /**
     * Démarre le stage. Une mise en stage est créée directement {@code EN_COURS}
     * (ped1.md, section 1.3) : l'opération est donc idempotente et ne sert plus
     * qu'à renseigner une date de début absente.
     */
    public void demarrer() {
        if (statutStage != StatutStage.EN_COURS) {
            throw new IllegalStateException(
                    "Seul un stage en cours peut être démarré (statut actuel : "
                            + statutStage + ").");
        }
        if (this.dateDebut == null) {
            this.dateDebut = LocalDate.now();
        }
    }

    /**
     * Termine le stage. Seul un stage {@code EN_COURS} peut être terminé.
     * Le renouvellement ne change pas le statut : la période prolongée reste
     * {@code EN_COURS} avec de nouvelles dates (RG-46 / RG-49).
     */
    public void terminer() {
        if (statutStage != StatutStage.EN_COURS) {
            throw new IllegalStateException(
                    "Seul un stage en cours peut être terminé (statut actuel : "
                            + statutStage + ").");
        }
        this.dateFin = LocalDate.now();
        this.statutStage = StatutStage.TERMINEE;
    }

    /**
     * Renouvelle le stage pour une nouvelle période de trois mois au maximum
     * (RG-46). Le renouvellement reste {@code EN_COURS} ; il n'est autorisé
     * qu'une seule fois, ce que le cas d'usage vérifie en amont.
     */
    public void renouveler(LocalDate nouvelleDateDebut, LocalDate nouvelleDateFin) {
        if (statutStage == StatutStage.ANNULEE) {
            throw new MiseEnStageNonAnnulableException(
                    idMiseStage, "le stage est annulé.");
        }
        if (statutStage == StatutStage.DECROCHAGE) {
            throw new MiseEnStageNonAnnulableException(
                    idMiseStage, "le diplômé a déclaré un décrochage.");
        }
        exigerDates(nouvelleDateDebut, nouvelleDateFin);
        if (nouvelleDateFin.isAfter(nouvelleDateDebut.plusMonths(DUREE_MAX_MOIS))) {
            throw new DureeStageDepasseeException(
                    "Une période de renouvellement ne peut pas dépasser "
                            + DUREE_MAX_MOIS + " mois.");
        }
        this.dateDebut = nouvelleDateDebut;
        this.dateFin = nouvelleDateFin;
        this.statutStage = StatutStage.EN_COURS;
    }

    /**
     * Annulation par le responsable FONEA (RG-28) : l'auteur, la date et le
     * motif sont conservés (RG-29). Un stage déjà annulé ne peut pas l'être
     * deux fois ; un stage clos par un décrochage n'est pas annulable.
     */
    public void annuler(String idAuteur, LocalDateTime date, String motif) {
        if (statutStage == StatutStage.ANNULEE) {
            throw new MiseEnStageDejaAnnuleeException(idMiseStage);
        }
        if (statutStage == StatutStage.DECROCHAGE) {
            throw new MiseEnStageNonAnnulableException(
                    idMiseStage, "le diplômé a déclaré un décrochage.");
        }
        if (statutStage != StatutStage.EN_COURS && statutStage != StatutStage.TERMINEE) {
            throw new MiseEnStageNonAnnulableException(
                    idMiseStage, "le statut courant est " + statutStage + ".");
        }
        exigerAuteur(idAuteur);
        exigerMotif(motif);
        this.idAuteurAnnulation = idAuteur.trim();
        this.dateAnnulation = date != null ? date : LocalDateTime.now();
        this.motifAnnulation = motif.trim();
        this.statutStage = StatutStage.ANNULEE;
    }

    public void changerStatut(StatutStage nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut ne peut pas être null.");
        }
        this.statutStage = nouveauStatut;
    }

    public boolean estEnCours() { return statutStage == StatutStage.EN_COURS; }

    public boolean estAnnulee() { return statutStage == StatutStage.ANNULEE; }

    /**
     * Enregistre l'issue du stage en matière d'insertion (RG-52) : vrai tant
     * qu'aucun contrat n'a été accepté, faux dès que le diplômé est inséré.
     */
    public void marquerSansInsertion(boolean sansInsertion) {
        this.sansInsertion = sansInsertion;
    }

    public boolean isSansInsertion() { return sansInsertion; }

    public int calculerDureeRestante() {
        if (dateFin == null) throw new IllegalStateException("La date de fin n'est pas définie.");
        LocalDate auj = LocalDate.now();
        if (!auj.isBefore(dateFin)) return 0;
        return (int) ChronoUnit.DAYS.between(auj, dateFin);
    }

    private static void exigerDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les dates de début et de fin sont obligatoires.");
        }
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure ou égale à la date de début.");
        }
    }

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

    public String getIdMiseStage() { return idMiseStage; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public StatutStage getStatutStage() { return statutStage; }
    public String getIdSelection() { return idSelection; }
    public String getIdEntreprise() { return idEntreprise; }
    public String getIdAuteurAnnulation() { return idAuteurAnnulation; }
    public LocalDateTime getDateAnnulation() { return dateAnnulation; }
    public String getMotifAnnulation() { return motifAnnulation; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MiseEnStage that = (MiseEnStage) o;
        return Objects.equals(idMiseStage, that.idMiseStage);
    }
    @Override public int hashCode() { return Objects.hash(idMiseStage); }
    @Override public String toString() {
        return "MiseEnStage{idMiseStage='" + idMiseStage +
                "', statut='" + statutStage + "'}";
    }
}

