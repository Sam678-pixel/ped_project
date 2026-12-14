package fonea.ped.usecase;

import java.util.Collections;
import java.util.Map;

/**
 * Indicateurs du tableau de bord FONEA (RG-53).
 *
 * <p>Les compteurs portent sur l'ensemble du dispositif : candidatures par
 * statut, stages en cours ou terminés, décrochages et insertions. Le taux
 * d'insertion est la part des stages terminés qui ont donné lieu à un contrat
 * accepté, exprimée en pourcentage avec une décimale.</p>
 */
public class StatistiquesResponse {

    private final long nombreCandidatures;
    private final Map<String, Long> candidaturesParStatut;
    private final long nombreStagesEnCours;
    private final long nombreStagesTermines;
    private final long nombreDecrochages;
    private final long nombreInsertions;
    private final double tauxInsertion;

    public StatistiquesResponse(long nombreCandidatures,
                                Map<String, Long> candidaturesParStatut,
                                long nombreStagesEnCours,
                                long nombreStagesTermines,
                                long nombreDecrochages,
                                long nombreInsertions,
                                double tauxInsertion) {
        this.nombreCandidatures = nombreCandidatures;
        this.candidaturesParStatut = Collections.unmodifiableMap(candidaturesParStatut);
        this.nombreStagesEnCours = nombreStagesEnCours;
        this.nombreStagesTermines = nombreStagesTermines;
        this.nombreDecrochages = nombreDecrochages;
        this.nombreInsertions = nombreInsertions;
        this.tauxInsertion = tauxInsertion;
    }

    public long getNombreCandidatures() { return nombreCandidatures; }
    public Map<String, Long> getCandidaturesParStatut() { return candidaturesParStatut; }
    public long getNombreStagesEnCours() { return nombreStagesEnCours; }
    public long getNombreStagesTermines() { return nombreStagesTermines; }
    public long getNombreDecrochages() { return nombreDecrochages; }
    public long getNombreInsertions() { return nombreInsertions; }
    public double getTauxInsertion() { return tauxInsertion; }
}

