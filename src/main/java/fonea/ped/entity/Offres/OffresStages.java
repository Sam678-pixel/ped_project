package fonea.ped.entity.Offres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import fonea.ped.entity.exceptions.ModificationOffreImpossibleException;
import fonea.ped.entity.exceptions.OffreIncompleteException;
import fonea.ped.entity.exceptions.TransitionOffreImpossibleException;

/**
 * Offre de stage (RG-10 à RG-22).
 *
 * <p>Les transitions de statut sont explicites : aucune méthode ne permet de
 * poser un statut arbitraire. Le nombre de places est <b>indicatif</b>
 * (RG-11) : il n'est jamais décrémenté et ne conditionne pas la candidature.</p>
 *
 * <p>La version est incrémentée à chaque modification métier (champs, images,
 * transitions) afin de permettre un contrôle de concurrence optimiste
 * (RG-19/RG-20).</p>
 */
public class OffresStages {

    private String idOffre;
    private String intitule;
    private String description;
    private String villeStage;
    private Integer dureeMois;
    private StatutOffre statutOffre;
    private Integer nbrePlaces;
    private String idPoste;
    private String idDomaine;
    private String idConvention;

    private LocalDate dateCloture;
    private int version;
    private String idCreateur;
    private String idDernierModificateur;
    private String idValidateur;
    private LocalDateTime dateCreation;
    private LocalDateTime dateSoumission;
    private LocalDateTime dateValidation;
    private LocalDateTime dateDerniereModification;
    private boolean dejaPubliee;

    /** Constructeur historique conservé pour les appels existants et les tests. */
    public OffresStages(String idOffre, String intitule, String description,
                        String villeStage, Integer dureeMois, StatutOffre statutOffre,
                        Integer nbrePlaces, String idPoste, String idDomaine,
                        String idConvention) {
        this(idOffre, intitule, description, villeStage, dureeMois, statutOffre,
                nbrePlaces, idPoste, idDomaine, idConvention,
                null, 0, null, null, null, null, null, null, null, false);
    }

    public OffresStages(String idOffre, String intitule, String description,
                        String villeStage, Integer dureeMois, StatutOffre statutOffre,
                        Integer nbrePlaces, String idPoste, String idDomaine,
                        String idConvention, LocalDate dateCloture, int version,
                        String idCreateur, String idDernierModificateur, String idValidateur,
                        LocalDateTime dateCreation, LocalDateTime dateSoumission,
                        LocalDateTime dateValidation, LocalDateTime dateDerniereModification,
                        boolean dejaPubliee) {
        this.idOffre = idOffre;
        this.intitule = intitule;
        this.description = description;
        this.villeStage = villeStage;
        this.dureeMois = dureeMois;
        this.statutOffre = statutOffre != null ? statutOffre : StatutOffre.BROUILLON;
        this.nbrePlaces = nbrePlaces != null ? nbrePlaces : 0;
        this.idPoste = idPoste;
        this.idDomaine = idDomaine;
        this.idConvention = idConvention;
        this.dateCloture = dateCloture;
        this.version = version;
        this.idCreateur = idCreateur;
        this.idDernierModificateur = idDernierModificateur;
        this.idValidateur = idValidateur;
        this.dateCreation = dateCreation;
        this.dateSoumission = dateSoumission;
        this.dateValidation = dateValidation;
        this.dateDerniereModification = dateDerniereModification;
        this.dejaPubliee = dejaPubliee;
    }

    // ==================== Transitions ====================

    /** Brouillon → En_attente (RG-10). */
    public void soumettre(String idActeur) {
        exigerStatut(StatutOffre.BROUILLON, "soumise");
        exigerChampsObligatoires();
        this.statutOffre = StatutOffre.EN_ATTENTE;
        this.dateSoumission = LocalDateTime.now();
        toucher(idActeur);
    }

    /**
     * En_attente ou Suspendue → Publiee (RG-15/RG-16).
     *
     * @return {@code true} s'il s'agit de la première publication (RG-22).
     */
    public boolean publier(String idValidateur) {
        exigerStatut(StatutOffre.EN_ATTENTE, StatutOffre.SUSPENDUE, "publiée");
        boolean premiere = !this.dejaPubliee;
        this.statutOffre = StatutOffre.PUBLIEE;
        this.idValidateur = idValidateur;
        this.dateValidation = LocalDateTime.now();
        this.dejaPubliee = true;
        toucher(idValidateur);
        return premiere;
    }

    /** Publiee → Suspendue (RG-16). */
    public void suspendre(String idActeur) {
        exigerStatut(StatutOffre.PUBLIEE, "suspendue");
        this.statutOffre = StatutOffre.SUSPENDUE;
        toucher(idActeur);
    }

    /** Publiee ou Suspendue → Retiree (RG-17). */
    public void retirer(String idActeur) {
        exigerStatut(StatutOffre.PUBLIEE, StatutOffre.SUSPENDUE, "retirée");
        this.statutOffre = StatutOffre.RETIREE;
        toucher(idActeur);
    }

    /** Clôture automatique à la date prévue (RG-18). */
    public void cloturer(LocalDate date) {
        exigerStatut(StatutOffre.PUBLIEE, StatutOffre.SUSPENDUE, "clôturée");
        if (dateCloture == null || dateCloture.isAfter(date)) {
            throw new TransitionOffreImpossibleException(
                    idOffre, statutOffre, "clôturée avant sa date de clôture");
        }
        this.statutOffre = StatutOffre.CLOTUREE;
        toucher(null);
    }

    // ==================== Modification ====================

    public boolean estModifiable() {
        return statutOffre == StatutOffre.BROUILLON
                || statutOffre == StatutOffre.EN_ATTENTE
                || statutOffre == StatutOffre.SUSPENDUE;
    }

    public void exigerModifiable() {
        if (!estModifiable()) {
            throw new ModificationOffreImpossibleException(idOffre, statutOffre);
        }
    }

    /** Applique une correction (RG-13) et incrémente la version (RG-20). */
    public void modifier(String intitule, String description, String villeStage,
                         Integer dureeMois, Integer nbrePlaces, String idPoste,
                         String idDomaine, String idConvention, LocalDate dateCloture,
                         String idActeur) {
        exigerModifiable();
        if (dateCloture == null) {
            throw new OffreIncompleteException(idOffre, "dateCloture");
        }
        this.intitule = intitule;
        this.description = description;
        this.villeStage = villeStage;
        this.dureeMois = dureeMois;
        this.nbrePlaces = nbrePlaces != null ? nbrePlaces : 0;
        this.idPoste = idPoste;
        this.idDomaine = idDomaine;
        this.idConvention = idConvention;
        this.dateCloture = dateCloture;
        toucher(idActeur);
    }

    /** Corrige la date de clôture avant expiration (RG-18). */
    public void replanifierDateCloture(LocalDate nouvelleDate, String idActeur) {
        exigerModifiable();
        if (nouvelleDate == null || !nouvelleDate.isAfter(LocalDate.now())) {
            throw new fonea.ped.entity.exceptions.DateInvalideException(
                    "La nouvelle date de clôture doit être postérieure à aujourd'hui.");
        }
        this.dateCloture = nouvelleDate;
        toucher(idActeur);
    }

    /** Trace une modification d'image : la version est contrôlée (RG-20). */
    public void enregistrerModificationImage(String idActeur) {
        exigerModifiable();
        toucher(idActeur);
    }

    // ==================== Consultation ====================

    public boolean estPublique() {
        return statutOffre == StatutOffre.PUBLIEE || statutOffre == StatutOffre.SUSPENDUE;
    }

    /** Vrai si la date de clôture est atteinte et que l'offre doit être clôturée. */
    public boolean estEcheance(LocalDate date) {
        return dateCloture != null
                && !dateCloture.isAfter(date)
                && (statutOffre == StatutOffre.PUBLIEE || statutOffre == StatutOffre.SUSPENDUE);
    }

    /** Candidatures ouvertes pendant Publiee et Suspendue, avant la date de clôture. */
    public boolean estOuverteAuxCandidatures(LocalDate date) {
        return estPublique() && (dateCloture == null || dateCloture.isAfter(date));
    }

    private void exigerChampsObligatoires() {
        if (intitule == null || intitule.isBlank()) throw new OffreIncompleteException(idOffre, "intitule");
        if (description == null || description.isBlank()) throw new OffreIncompleteException(idOffre, "description");
        if (villeStage == null || villeStage.isBlank()) throw new OffreIncompleteException(idOffre, "villeStage");
        if (dureeMois == null) throw new OffreIncompleteException(idOffre, "duree");
        if (idPoste == null || idPoste.isBlank()) throw new OffreIncompleteException(idOffre, "idPoste");
        if (idDomaine == null || idDomaine.isBlank()) throw new OffreIncompleteException(idOffre, "idDomaine");
        if (idConvention == null || idConvention.isBlank()) throw new OffreIncompleteException(idOffre, "idConvention");
        if (dateCloture == null) throw new OffreIncompleteException(idOffre, "dateCloture");
    }

    private void exigerStatut(StatutOffre attendu, String action) {
        exigerStatut(attendu, null, action);
    }

    private void exigerStatut(StatutOffre attendu, StatutOffre second, String action) {
        boolean autorise = statutOffre == attendu || (second != null && statutOffre == second);
        if (!autorise) {
            throw new TransitionOffreImpossibleException(idOffre, statutOffre, action);
        }
    }

    private void toucher(String idActeur) {
        this.version++;
        this.dateDerniereModification = LocalDateTime.now();
        if (idActeur != null && !idActeur.isBlank()) {
            this.idDernierModificateur = idActeur;
        }
    }

    // ==================== Getters ====================

    public String getIdOffre() { return idOffre; }
    public String getIntitule() { return intitule; }
    public String getDescription() { return description; }
    public String getVilleStage() { return villeStage; }
    public Integer getDureeMois() { return dureeMois; }
    public StatutOffre getStatutOffre() { return statutOffre; }
    public Integer getNbrePlaces() { return nbrePlaces; }
    public String getIdPoste() { return idPoste; }
    public String getIdDomaine() { return idDomaine; }
    public String getIdConvention() { return idConvention; }
    public LocalDate getDateCloture() { return dateCloture; }
    public int getVersion() { return version; }
    public String getIdCreateur() { return idCreateur; }
    public String getIdDernierModificateur() { return idDernierModificateur; }
    public String getIdValidateur() { return idValidateur; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public LocalDateTime getDateSoumission() { return dateSoumission; }
    public LocalDateTime getDateValidation() { return dateValidation; }
    public LocalDateTime getDateDerniereModification() { return dateDerniereModification; }
    public boolean isDejaPubliee() { return dejaPubliee; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OffresStages that = (OffresStages) o;
        return Objects.equals(idOffre, that.idOffre);
    }
    @Override public int hashCode() { return Objects.hash(idOffre); }
    @Override public String toString() {
        return "OffresStages{idOffre='" + idOffre + "', intitule='" + intitule +
                "', statutOffre='" + statutOffre + "', version=" + version + "}";
    }
}

