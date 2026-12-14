package fonea.ped.entity.recrutement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import fonea.ped.entity.exceptions.AuteurDecisionObligatoireException;
import fonea.ped.entity.exceptions.DocumentsIncompletsException;
import fonea.ped.entity.exceptions.MotifCandidatureObligatoireException;
import fonea.ped.entity.exceptions.TransitionCandidatureImpossibleException;

/**
 * Candidature d'un diplômé à une offre.
 *
 * <p>Les transitions sont explicites (RG-25) : le circuit normal est
 * {@code EN_ATTENTE → PRESELECTIONNEE → SELECTIONNEE → VALIDEE}. Les statuts
 * terminaux {@code REJETEE}, {@code DESISTEE}, {@code CADUQUE} et
 * {@code ANNULEE} passent obligatoirement par une méthode dédiée qui enregistre
 * l'auteur, la date et le motif (RG-26, RG-28, RG-29).</p>
 */
public class Candidature {

    /** Auteur enregistré pour les décisions prises par le système. */
    public static final String AUTEUR_SYSTEME = "SYSTEME";

    /** Types de documents exigés au dépôt (RG-23). */
    public static final Set<String> TYPES_DOCUMENTS_OBLIGATOIRES = Set.of(
            "CV", "IDENTITE", "DIPLOME", "RECEPISSE", "PHOTO");

    private String idCandidature;
    private LocalDate dateDepot;
    private StatutCandidature statutCandidature;
    private String idDiplome;
    private String idPublication;
    private List<Document> documents;

    private String idAuteurAnnulation;
    private LocalDateTime dateAnnulation;
    private String motifAnnulation;
    private PhaseCandidature phaseAnnulation;

    private String idAuteurRejet;
    private LocalDateTime dateRejet;
    private String motifRejet;

    public Candidature(String idCandidature, LocalDate dateDepot,
                       StatutCandidature statutCandidature, String idDiplome,
                       String idPublication, List<Document> documents) {
        this(idCandidature, dateDepot, statutCandidature, idDiplome, idPublication,
                documents, null, null, null, null, null, null, null);
    }

    public Candidature(String idCandidature, LocalDate dateDepot,
                       StatutCandidature statutCandidature, String idDiplome,
                       String idPublication, List<Document> documents,
                       String idAuteurAnnulation, LocalDateTime dateAnnulation,
                       String motifAnnulation, PhaseCandidature phaseAnnulation,
                       String idAuteurRejet, LocalDateTime dateRejet,
                       String motifRejet) {
        this.idCandidature = idCandidature;
        this.dateDepot = dateDepot;
        this.statutCandidature = statutCandidature != null
                ? statutCandidature : StatutCandidature.EN_ATTENTE;
        this.idDiplome = idDiplome;
        this.idPublication = idPublication;
        this.documents = documents != null ? new ArrayList<>(documents) : new ArrayList<>();
        this.idAuteurAnnulation = idAuteurAnnulation;
        this.dateAnnulation = dateAnnulation;
        this.motifAnnulation = motifAnnulation;
        this.phaseAnnulation = phaseAnnulation;
        this.idAuteurRejet = idAuteurRejet;
        this.dateRejet = dateRejet;
        this.motifRejet = motifRejet;
    }

    /**
     * Dépose la candidature. Le dépôt n'est possible qu'une fois et exige les
     * cinq documents de RG-23.
     */
    public void deposer() {
        if (dateDepot != null || statutCandidature != StatutCandidature.EN_ATTENTE) {
            throw new TransitionCandidatureImpossibleException(
                    "La candidature a déjà été déposée.");
        }
        if (!sontDocumentsComplets()) {
            throw new DocumentsIncompletsException();
        }
        this.dateDepot = LocalDate.now();
    }

    /**
     * Circuit normal de traitement de la candidature. Les statuts terminaux
     * passent par {@link #rejeter}, {@link #retirer}, {@link #annuler} ou
     * {@link #marquerCaduque}.
     */
    public void changerStatut(StatutCandidature nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut ne peut pas être null.");
        }
        if (!transitionAutorisee(nouveauStatut)) {
            throw new TransitionCandidatureImpossibleException(
                    statutCandidature, nouveauStatut);
        }
        this.statutCandidature = nouveauStatut;
    }

    /**
     * Retrait par le diplômé (RG-26) : candidature ou sélection. La phase est
     * déduite du statut courant et enregistrée avec l'auteur, la date et le
     * motif (RG-29).
     */
    public void retirer(String idAuteur, LocalDateTime date, String motif) {
        if (statutCandidature != StatutCandidature.EN_ATTENTE
                && statutCandidature != StatutCandidature.PRESELECTIONNEE
                && statutCandidature != StatutCandidature.SELECTIONNEE) {
            throw new TransitionCandidatureImpossibleException(
                    statutCandidature, StatutCandidature.DESISTEE);
        }
        enregistrerAnnulation(idAuteur, date, motif,
                phaseDe(statutCandidature), StatutCandidature.DESISTEE);
    }

    /**
     * Annulation par un responsable (RG-28) : sélection annulée par
     * l'entreprise ou mise en stage annulée par le responsable FONEA.
     */
    public void annuler(String idAuteur, LocalDateTime date, String motif) {
        if (statutCandidature != StatutCandidature.SELECTIONNEE
                && statutCandidature != StatutCandidature.VALIDEE) {
            throw new TransitionCandidatureImpossibleException(
                    statutCandidature, StatutCandidature.ANNULEE);
        }
        enregistrerAnnulation(idAuteur, date, motif,
                phaseDe(statutCandidature), StatutCandidature.ANNULEE);
    }

    /**
     * Rejet par FONEA ou par l'entreprise (§1.2) : l'auteur, la date et le
     * motif sont conservés.
     */
    public void rejeter(String idAuteur, LocalDateTime date, String motif) {
        if (statutCandidature != StatutCandidature.EN_ATTENTE
                && statutCandidature != StatutCandidature.PRESELECTIONNEE
                && statutCandidature != StatutCandidature.SELECTIONNEE) {
            throw new TransitionCandidatureImpossibleException(
                    statutCandidature, StatutCandidature.REJETEE);
        }
        exigerAuteur(idAuteur);
        exigerMotif(motif);
        this.idAuteurRejet = idAuteur.trim();
        this.dateRejet = exigerDate(date);
        this.motifRejet = motif.trim();
        this.statutCandidature = StatutCandidature.REJETEE;
    }

    /**
     * Caducité prononcée par le système (RG-27) : uniquement jusqu'à la
     * présélection. Au-delà, le processus suit son cours.
     */
    public void marquerCaduque(String motif) {
        if (statutCandidature != StatutCandidature.EN_ATTENTE
                && statutCandidature != StatutCandidature.PRESELECTIONNEE) {
            throw new TransitionCandidatureImpossibleException(
                    statutCandidature, StatutCandidature.CADUQUE);
        }
        enregistrerAnnulation(AUTEUR_SYSTEME, LocalDateTime.now(), motif,
                phaseDe(statutCandidature), StatutCandidature.CADUQUE);
    }

    /**
     * Caducité provoquée par la mise en stage du diplômé dans une autre
     * entreprise (RG-44). Contrairement à la caducité d'expiration (RG-38),
     * elle peut frapper une candidature déjà {@code SELECTIONNEE}.
     */
    public void marquerCaduqueParMiseEnStage(String motif) {
        if (statutCandidature != StatutCandidature.PRESELECTIONNEE
                && statutCandidature != StatutCandidature.SELECTIONNEE) {
            throw new TransitionCandidatureImpossibleException(
                    statutCandidature, StatutCandidature.CADUQUE);
        }
        enregistrerAnnulation(AUTEUR_SYSTEME, LocalDateTime.now(), motif,
                phaseDe(statutCandidature), StatutCandidature.CADUQUE);
    }

    public boolean estTerminale() {
        return statutCandidature == StatutCandidature.REJETEE
                || statutCandidature == StatutCandidature.DESISTEE
                || statutCandidature == StatutCandidature.CADUQUE
                || statutCandidature == StatutCandidature.ANNULEE;
    }

    private boolean transitionAutorisee(StatutCandidature cible) {
        return (statutCandidature == StatutCandidature.EN_ATTENTE
                    && cible == StatutCandidature.PRESELECTIONNEE)
                || (statutCandidature == StatutCandidature.PRESELECTIONNEE
                    && cible == StatutCandidature.SELECTIONNEE)
                || (statutCandidature == StatutCandidature.SELECTIONNEE
                    && cible == StatutCandidature.VALIDEE);
    }

    private void enregistrerAnnulation(String idAuteur, LocalDateTime date,
                                       String motif, PhaseCandidature phase,
                                       StatutCandidature cible) {
        exigerAuteur(idAuteur);
        exigerMotif(motif);
        this.idAuteurAnnulation = idAuteur.trim();
        this.dateAnnulation = exigerDate(date);
        this.motifAnnulation = motif.trim();
        this.phaseAnnulation = phase;
        this.statutCandidature = cible;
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

    private static LocalDateTime exigerDate(LocalDateTime date) {
        if (date == null) {
            throw new IllegalArgumentException("La date de la décision est obligatoire.");
        }
        return date;
    }

    private static PhaseCandidature phaseDe(StatutCandidature statut) {
        return switch (statut) {
            case EN_ATTENTE -> PhaseCandidature.CANDIDATURE;
            case PRESELECTIONNEE -> PhaseCandidature.PRESELECTION;
            case SELECTIONNEE -> PhaseCandidature.SELECTION;
            case VALIDEE -> PhaseCandidature.MISE_EN_STAGE;
            default -> throw new TransitionCandidatureImpossibleException(
                    "Aucune phase n'est associée au statut " + statut + ".");
        };
    }

    public String getIdCandidature() { return idCandidature; }
    public LocalDate getDateDepot() { return dateDepot; }
    public StatutCandidature getStatutCandidature() { return statutCandidature; }
    public String getIdDiplome() { return idDiplome; }
    public String getIdPublication() { return idPublication; }
    public String getIdAuteurAnnulation() { return idAuteurAnnulation; }
    public LocalDateTime getDateAnnulation() { return dateAnnulation; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public PhaseCandidature getPhaseAnnulation() { return phaseAnnulation; }
    public String getIdAuteurRejet() { return idAuteurRejet; }
    public LocalDateTime getDateRejet() { return dateRejet; }
    public String getMotifRejet() { return motifRejet; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Candidature that = (Candidature) o;
        return Objects.equals(idCandidature, that.idCandidature);
    }
    @Override public int hashCode() { return Objects.hash(idCandidature); }
    @Override public String toString() {
        return "Candidature{idCandidature='" + idCandidature +
                "', statut='" + statutCandidature + "'}";
    }

    public void ajouterDocument(Document document) {
        if (document == null) {
            throw new IllegalArgumentException("Le document ne peut pas être null.");
        }
        boolean existeDeja = this.documents.stream()
                .anyMatch(doc -> Objects.equals(doc.getIdDocument(), document.getIdDocument()));
        if (!existeDeja) {
            this.documents.add(document);
        }
    }

    /**
     * Supprime un document par son identifiant.
     */
    public void supprimerDocument(String documentId) {
        this.documents.removeIf(doc -> Objects.equals(doc.getIdDocument(), documentId));
    }

    /**
     * Les cinq pièces de RG-23 doivent être présentes : CV, CNI, diplôme,
     * récépissé et photo.
     */
    public boolean sontDocumentsComplets() {
        if (this.documents == null || this.documents.isEmpty()) {
            return false;
        }
        Set<String> types = new LinkedHashSet<>();
        for (Document document : this.documents) {
            if (document != null && document.getIdTypeDocument() != null) {
                types.add(document.getIdTypeDocument().trim().toUpperCase(Locale.ROOT));
            }
        }
        return types.containsAll(TYPES_DOCUMENTS_OBLIGATOIRES);
    }

    public List<Document> getDocuments() {
        return documents;
    }
}

