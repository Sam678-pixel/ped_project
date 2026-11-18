package fonea.ped.useCase.useCaseMiseEnStage.UseCase.renouvelerstage;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.domain.MiseEnStage.Renouvellement;
import fonea.ped.domain.MiseEnStage.StatutStage;
import fonea.ped.domain.exceptions.DatesRenouvellementInvalidesException;
import fonea.ped.domain.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.domain.exceptions.RenouvellementDejaExistantException;
import fonea.ped.domain.exceptions.RenouvellementImpossibleException;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.RenouvellementRepository;

/**
 * Renouvellement d'une mise en stage, une seule fois (RG-46, RG-49).
 *
 * <p>La nouvelle période dure trois mois au maximum et prend la suite de la
 * précédente. La durée totale du stage, calculée depuis la date de début
 * initiale, ne peut pas dépasser six mois.</p>
 */
@Service
@Transactional
public class RenouvelerStageUseCase {

    private static final int DUREE_TOTALE_MAX_MOIS = 6;

    private final MiseEnStageRepository miseEnStageRepository;
    private final RenouvellementRepository renouvellementRepository;

    public RenouvelerStageUseCase(MiseEnStageRepository miseEnStageRepository,
                                  RenouvellementRepository renouvellementRepository) {
        this.miseEnStageRepository = miseEnStageRepository;
        this.renouvellementRepository = renouvellementRepository;
    }

    public RenouvelerStageResponse executer(RenouvelerStageRequest request) {

        // 1. Vérifier l'existence de la mise en stage.
        MiseEnStage miseEnStage = miseEnStageRepository.trouverParId(request.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(request.getIdMiseStage()));

        // 2. Le stage doit être en cours ou terminé (ni annulé, ni en décrochage).
        if (miseEnStage.getStatutStage() != StatutStage.EN_COURS
                && miseEnStage.getStatutStage() != StatutStage.TERMINEE) {
            throw new RenouvellementImpossibleException(
                    miseEnStage.getIdMiseStage(),
                    miseEnStage.getStatutStage().name());
        }

        // 3. Un seul renouvellement est autorisé.
        if (renouvellementRepository.existeParMiseEnStage(miseEnStage.getIdMiseStage())) {
            throw new RenouvellementDejaExistantException(miseEnStage.getIdMiseStage());
        }

        // 4. La nouvelle période dure trois mois au maximum.
        LocalDate nouvelleDebut = request.getNouvelleDateDebut();
        LocalDate nouvelleFin = request.getNouvelleDateFin();
        if (nouvelleDebut == null || nouvelleFin == null) {
            throw new DatesRenouvellementInvalidesException(
                    "Les dates de début et de fin du renouvellement sont obligatoires.");
        }
        if (nouvelleFin.isBefore(nouvelleDebut)) {
            throw new DatesRenouvellementInvalidesException(
                    "La date de fin du renouvellement doit être postérieure ou égale à la date de début.");
        }
        if (nouvelleFin.isAfter(nouvelleDebut.plusMonths(MiseEnStage.DUREE_MAX_MOIS))) {
            throw new DatesRenouvellementInvalidesException(
                    "Une période de renouvellement ne peut pas dépasser "
                            + MiseEnStage.DUREE_MAX_MOIS + " mois.");
        }

        // 5. La nouvelle période prend la suite de la précédente, sans trou.
        LocalDate finPrecedente = miseEnStage.getDateFin();
        if (finPrecedente == null
                || nouvelleDebut.isBefore(finPrecedente)
                || nouvelleDebut.isAfter(finPrecedente.plusDays(1))) {
            throw new DatesRenouvellementInvalidesException(
                    "Le renouvellement doit commencer le jour de fin de la période précédente "
                            + "ou le lendemain.");
        }

        // 6. La durée totale ne peut pas dépasser six mois (RG-49).
        LocalDate debutInitial = miseEnStage.getDateDebut();
        if (debutInitial == null
                || nouvelleFin.isAfter(debutInitial.plusMonths(DUREE_TOTALE_MAX_MOIS))) {
            throw new DatesRenouvellementInvalidesException(
                    "La durée totale du stage ne peut pas dépasser "
                            + DUREE_TOTALE_MAX_MOIS + " mois.");
        }

        // 7. Création du renouvellement.
        Renouvellement renouvellement = new Renouvellement(
                renouvellementRepository.prochainId(),
                nouvelleDebut,
                nouvelleFin,
                miseEnStage.getIdMiseStage()
        );
        renouvellementRepository.sauvegarder(renouvellement);

        // 8. Le stage reste EN_COURS avec les nouvelles dates.
        miseEnStage.renouveler(nouvelleDebut, nouvelleFin);
        miseEnStageRepository.sauvegarder(miseEnStage);

        return new RenouvelerStageResponse(
                renouvellement.getIdRenouvellement(),
                renouvellement.getDateDebut(),
                renouvellement.getDateFin(),
                miseEnStage.getIdMiseStage(),
                miseEnStage.getStatutStage()
        );
    }
}
