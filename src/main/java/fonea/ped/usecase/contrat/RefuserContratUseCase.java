package fonea.ped.usecase.contrat;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.exceptions.ContratIntrouvableException;
import fonea.ped.entity.exceptions.InsertionIntrouvableException;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.entity.insertion.Contrat;
import fonea.ped.entity.insertion.Insertion;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

/**
 * Refus du contrat par le diplômé (RG-52).
 *
 * <p>Le contrat passe {@code REFUSE}, la date de réponse et le motif éventuel
 * sont conservés. La mise en stage reste « sans insertion » : le stage terminé
 * est enregistré comme tel.</p>
 */
@Service
@Transactional
public class RefuserContratUseCase {

    private final ContratRepository contratRepository;
    private final InsertionRepository insertionRepository;
    private final MiseEnStageRepository miseEnStageRepository;
    private final NotificationsRecrutement notifications;

    public RefuserContratUseCase(ContratRepository contratRepository,
                                 InsertionRepository insertionRepository,
                                 MiseEnStageRepository miseEnStageRepository,
                                 NotificationsRecrutement notifications) {
        this.contratRepository = contratRepository;
        this.insertionRepository = insertionRepository;
        this.miseEnStageRepository = miseEnStageRepository;
        this.notifications = notifications;
    }

    public RefuserContratResponse executer(RefuserContratRequest request) {

        // 1. Le contrat doit exister et être encore en attente de réponse.
        Contrat contrat = contratRepository.trouverParId(request.getIdContrat())
                .orElseThrow(() -> new ContratIntrouvableException(request.getIdContrat()));

        // 2. Le diplômé refuse : le contrat est clos et le motif est conservé.
        contrat.refuser(LocalDate.now(), request.getMotif());
        contratRepository.sauvegarder(contrat);

        // 3. Le stage terminé est enregistré comme sans insertion.
        MiseEnStage miseEnStage = miseEnStageDuContrat(contrat);
        miseEnStage.marquerSansInsertion(true);
        miseEnStageRepository.sauvegarder(miseEnStage);

        // 4. Le diplômé est notifié de la prise en compte de sa réponse.
        notifications.notifierCandidatDeSelection(
                miseEnStage.getIdSelection(),
                NotificationsRecrutement.CONTRAT_REFUSE,
                "Votre refus du contrat a été enregistré.");

        return new RefuserContratResponse(
                contrat.getIdContrat(),
                contrat.getIdInsertion(),
                contrat.getStatut(),
                contrat.getDateReponse(),
                contrat.getMotifRefus());
    }

    private MiseEnStage miseEnStageDuContrat(Contrat contrat) {
        Insertion insertion = insertionRepository.trouverParId(contrat.getIdInsertion())
                .orElseThrow(() -> new InsertionIntrouvableException(contrat.getIdInsertion()));
        return miseEnStageRepository.trouverParId(insertion.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(
                        insertion.getIdMiseStage()));
    }
}



