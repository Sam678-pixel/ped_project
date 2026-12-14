package fonea.ped.usecase.miseEnStage;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

/**
 * Cas d'usage « terminer un stage ».
 *
 * <p>Fait passer une mise en stage {@code EN_COURS} à {@code TERMINEE}.
 * Le renouvellement ne crée pas de statut : la période prolongée reste
 * {@code EN_COURS}. C'est la condition nécessaire à l'insertion
 * professionnelle, qui exige un stage terminé.</p>
 */
@Service
@Transactional
public class TerminerStageUseCase {

    private final MiseEnStageRepository miseEnStageRepository;

    public TerminerStageUseCase(MiseEnStageRepository miseEnStageRepository) {
        this.miseEnStageRepository = miseEnStageRepository;
    }

    public TerminerStageResponse executer(TerminerStageRequest request) {
        MiseEnStage miseEnStage = miseEnStageRepository
                .trouverParId(request.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(
                        request.getIdMiseStage()));

        miseEnStage.terminer();
        // Par défaut, un stage terminé est enregistré comme sans insertion :
        // seul un contrat accepté par le diplômé inversera ce marqueur (RG-52).
        miseEnStage.marquerSansInsertion(true);
        miseEnStageRepository.sauvegarder(miseEnStage);

        return new TerminerStageResponse(
                miseEnStage.getIdMiseStage(),
                miseEnStage.getDateDebut(),
                miseEnStage.getDateFin(),
                miseEnStage.getStatutStage());
    }
}



