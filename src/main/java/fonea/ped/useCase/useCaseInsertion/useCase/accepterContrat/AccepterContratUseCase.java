package fonea.ped.useCase.useCaseInsertion.useCase.accepterContrat;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.domain.exceptions.ContratIntrouvableException;
import fonea.ped.domain.exceptions.InsertionIntrouvableException;
import fonea.ped.domain.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.domain.insertion.Contrat;
import fonea.ped.domain.insertion.Insertion;
import fonea.ped.useCase.useCaseInsertion.ports.ContratRepository;
import fonea.ped.useCase.useCaseInsertion.ports.InsertionRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

/**
 * Acceptation du contrat par le diplômé (RG-52).
 *
 * <p>Le contrat passe {@code ACTIF} et la date de réponse est conservée. La
 * mise en stage associée n'est plus « sans insertion » : le diplômé est
 * effectivement inséré.</p>
 */
@Service
@Transactional
public class AccepterContratUseCase {

    private final ContratRepository contratRepository;
    private final InsertionRepository insertionRepository;
    private final MiseEnStageRepository miseEnStageRepository;
    private final NotificationsRecrutement notifications;

    public AccepterContratUseCase(ContratRepository contratRepository,
                                  InsertionRepository insertionRepository,
                                  MiseEnStageRepository miseEnStageRepository,
                                  NotificationsRecrutement notifications) {
        this.contratRepository = contratRepository;
        this.insertionRepository = insertionRepository;
        this.miseEnStageRepository = miseEnStageRepository;
        this.notifications = notifications;
    }

    public AccepterContratResponse executer(AccepterContratRequest request) {

        // 1. Le contrat doit exister et être encore en attente de réponse.
        Contrat contrat = contratRepository.trouverParId(request.getIdContrat())
                .orElseThrow(() -> new ContratIntrouvableException(request.getIdContrat()));

        // 2. Le diplômé accepte : le contrat devient actif.
        contrat.accepter(LocalDate.now());
        contratRepository.sauvegarder(contrat);

        // 3. Le stage terminé n'est plus « sans insertion ».
        MiseEnStage miseEnStage = miseEnStageDuContrat(contrat);
        miseEnStage.marquerSansInsertion(false);
        miseEnStageRepository.sauvegarder(miseEnStage);

        // 4. Le diplômé est notifié de la prise en compte de sa réponse.
        notifications.notifierCandidatDeSelection(
                miseEnStage.getIdSelection(),
                NotificationsRecrutement.CONTRAT_ACCEPTE,
                "Votre acceptation du contrat a été enregistrée.");

        return new AccepterContratResponse(
                contrat.getIdContrat(),
                contrat.getIdInsertion(),
                contrat.getStatut(),
                contrat.getDateReponse());
    }

    private MiseEnStage miseEnStageDuContrat(Contrat contrat) {
        Insertion insertion = insertionRepository.trouverParId(contrat.getIdInsertion())
                .orElseThrow(() -> new InsertionIntrouvableException(contrat.getIdInsertion()));
        return miseEnStageRepository.trouverParId(insertion.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(
                        insertion.getIdMiseStage()));
    }
}
