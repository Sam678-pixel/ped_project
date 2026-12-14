package fonea.ped.usecase.miseEnStage;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

/**
 * Cas d'usage « démarrer un stage ».
 *
 * <p>Fait passer une mise en stage {@code EN_COURS} : l'opération est
 * idempotente et complète la date de début si elle est absente. Une mise en
 * stage est créée directement {@code EN_COURS} (ped1.md, section 1.3).</p>
 */
@Service
@Transactional
public class DemarrerStageUseCase {

    private final MiseEnStageRepository miseEnStageRepository;

    public DemarrerStageUseCase(MiseEnStageRepository miseEnStageRepository) {
        this.miseEnStageRepository = miseEnStageRepository;
    }

    public DemarrerStageResponse executer(DemarrerStageRequest request) {
        MiseEnStage miseEnStage = miseEnStageRepository
                .trouverParId(request.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(
                        request.getIdMiseStage()));

        miseEnStage.demarrer();
        miseEnStageRepository.sauvegarder(miseEnStage);

        return new DemarrerStageResponse(
                miseEnStage.getIdMiseStage(),
                miseEnStage.getDateDebut(),
                miseEnStage.getDateFin(),
                miseEnStage.getStatutStage());
    }
}



