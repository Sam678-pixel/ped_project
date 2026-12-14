package fonea.ped.entity.recrutement;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

import fonea.ped.entity.exceptions.LotPreselectionDejaValideException;
import fonea.ped.entity.exceptions.TransitionLotImpossibleException;

/**
 * Lot de présélection d'une offre confié à un agent (RG-31 à RG-34).
 *
 * <p>Le lot porte la liste des candidatures à traiter et un quota indicatif.
 * L'agent traite chaque candidature puis valide son lot ; le responsable
 * valide ensuite l'ensemble des lots de l'offre.</p>
 */
public class LotPreselection {

    private String idLot;
    private String idOffre;
    private String idAgent;
    private int quota;
    private StatutLot statut;
    private LocalDate dateValidation;
    private List<String> idCandidatures;

    public LotPreselection(String idLot, String idOffre, String idAgent,
                           int quota, StatutLot statut, LocalDate dateValidation,
                           List<String> idCandidatures) {
        if (idLot == null || idLot.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du lot est obligatoire.");
        }
        if (idOffre == null || idOffre.isBlank()) {
            throw new IllegalArgumentException("L'offre du lot est obligatoire.");
        }
        if (idAgent == null || idAgent.isBlank()) {
            throw new IllegalArgumentException("L'agent du lot est obligatoire.");
        }
        if (quota < 0) {
            throw new IllegalArgumentException("Le quota du lot ne peut pas être négatif.");
        }
        this.idLot = idLot;
        this.idOffre = idOffre;
        this.idAgent = idAgent;
        this.quota = quota;
        this.statut = statut != null ? statut : StatutLot.AFFECTE;
        this.dateValidation = dateValidation;
        this.idCandidatures = normaliser(idCandidatures);
    }

    public LotPreselection(String idLot, String idOffre, String idAgent,
                           int quota, List<String> idCandidatures) {
        this(idLot, idOffre, idAgent, quota, StatutLot.AFFECTE, null, idCandidatures);
    }

    /** Passe le lot en cours de traitement au premier avis rendu (RG-33). */
    public void demarrer() {
        if (statut == StatutLot.VALIDE) {
            throw new TransitionLotImpossibleException(
                    "Un lot validé ne peut plus être rouvert.");
        }
        this.statut = StatutLot.EN_COURS;
    }

    /** Validation du lot par son agent (RG-33). */
    public void valider(LocalDate date) {
        if (statut == StatutLot.VALIDE) {
            throw new LotPreselectionDejaValideException(idLot);
        }
        if (date == null) {
            throw new IllegalArgumentException("La date de validation du lot est obligatoire.");
        }
        this.statut = StatutLot.VALIDE;
        this.dateValidation = date;
    }

    public boolean estValide() {
        return statut == StatutLot.VALIDE;
    }

    public boolean contient(String idCandidature) {
        return idCandidatures.contains(idCandidature);
    }

    public int taille() {
        return idCandidatures.size();
    }

    /** Quota effectif : le quota saisi, sinon la taille réelle du lot. */
    public int quotaEffectif() {
        return quota > 0 ? quota : idCandidatures.size();
    }

    private static List<String> normaliser(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<String> uniques = new LinkedHashSet<>();
        for (String id : ids) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(
                        "Une candidature du lot ne peut pas être vide.");
            }
            if (!uniques.add(id)) {
                throw new IllegalArgumentException(
                        "La candidature " + id + " est présente deux fois dans le lot.");
            }
        }
        return List.copyOf(uniques);
    }

    public String getIdLot() { return idLot; }
    public String getIdOffre() { return idOffre; }
    public String getIdAgent() { return idAgent; }
    public int getQuota() { return quota; }
    public StatutLot getStatut() { return statut; }
    public LocalDate getDateValidation() { return dateValidation; }
    public List<String> getIdCandidatures() { return idCandidatures; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LotPreselection that = (LotPreselection) o;
        return Objects.equals(idLot, that.idLot);
    }

    @Override public int hashCode() { return Objects.hash(idLot); }

    @Override public String toString() {
        return "LotPreselection{idLot='" + idLot + "', idAgent='" + idAgent
                + "', statut=" + statut + ", taille=" + idCandidatures.size() + "}";
    }
}

