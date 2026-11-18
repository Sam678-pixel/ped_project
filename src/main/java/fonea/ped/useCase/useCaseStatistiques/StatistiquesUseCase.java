package fonea.ped.useCase.useCaseStatistiques;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.domain.MiseEnStage.StatutStage;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseInsertion.ports.InsertionRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.DecrochageRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;

/**
 * Calcul des statistiques du dispositif (RG-53).
 *
 * <p>Les compteurs massifs passent par les agrégats SQL des repositories ; la
 * répartition par statut et le nombre de stages terminés s'appuient sur les
 * listes exposées par les ports. Aucune donnée nominative ne sort de ce cas
 * d'usage : seuls des agrégats sont renvoyés.</p>
 */
@Service
@Transactional(readOnly = true)
public class StatistiquesUseCase {

    private final CandidatureRepository candidatureRepository;
    private final MiseEnStageRepository miseEnStageRepository;
    private final InsertionRepository insertionRepository;
    private final DecrochageRepository decrochageRepository;

    public StatistiquesUseCase(CandidatureRepository candidatureRepository,
                               MiseEnStageRepository miseEnStageRepository,
                               InsertionRepository insertionRepository,
                               DecrochageRepository decrochageRepository) {
        this.candidatureRepository = candidatureRepository;
        this.miseEnStageRepository = miseEnStageRepository;
        this.insertionRepository = insertionRepository;
        this.decrochageRepository = decrochageRepository;
    }

    public StatistiquesResponse executer() {
        long nombreCandidatures = candidatureRepository.compterToutes();
        Map<String, Long> candidaturesParStatut = repartitionCandidatures(
                candidatureRepository.trouverToutes());

        List<MiseEnStage> stages = miseEnStageRepository.trouverToutes();
        long nombreStagesTermines = stages.stream()
                .filter(stage -> stage.getStatutStage() == StatutStage.TERMINEE)
                .count();

        long nombreInsertions = insertionRepository.compterInsertions();
        long nombreDecrochages = decrochageRepository.compterDecrochages();

        return new StatistiquesResponse(
                nombreCandidatures,
                candidaturesParStatut,
                miseEnStageRepository.compterStagesEnCours(),
                nombreStagesTermines,
                nombreDecrochages,
                nombreInsertions,
                tauxInsertion(nombreInsertions, nombreStagesTermines));
    }

    private static Map<String, Long> repartitionCandidatures(List<Candidature> candidatures) {
        Map<String, Long> repartition = new LinkedHashMap<>();
        for (StatutCandidature statut : StatutCandidature.values()) {
            repartition.put(statut.name(), 0L);
        }
        for (Candidature candidature : candidatures) {
            StatutCandidature statut = candidature.getStatutCandidature();
            String cle = statut != null ? statut.name() : StatutCandidature.EN_ATTENTE.name();
            repartition.merge(cle, 1L, Long::sum);
        }
        return repartition;
    }

    /** Part des stages terminés suivis d'une insertion, en pourcentage arrondi à 0,1. */
    private static double tauxInsertion(long nombreInsertions, long nombreStagesTermines) {
        if (nombreStagesTermines <= 0) {
            return 0.0;
        }
        double pourcentage = 100.0 * nombreInsertions / nombreStagesTermines;
        return Math.round(pourcentage * 10.0) / 10.0;
    }
}
