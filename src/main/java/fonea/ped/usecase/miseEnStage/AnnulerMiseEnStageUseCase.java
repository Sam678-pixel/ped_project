package fonea.ped.usecase.miseEnStage;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.entity.exceptions.PreselectionIntrouvableException;
import fonea.ped.entity.exceptions.SelectionIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

/**
 * Annulation d'une mise en stage par un responsable FONEA (RG-28).
 *
 * <p>On annule, on ne supprime pas : la mise en stage et la candidature
 * conservent l'auteur, la date et le motif (RG-29). Le diplômé est notifié.</p>
 */
@Service
@Transactional
public class AnnulerMiseEnStageUseCase {

    private final MiseEnStageRepository miseEnStageRepository;
    private final SelectionRepository selectionRepository;
    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final NotificationsRecrutement notifications;

    public AnnulerMiseEnStageUseCase(MiseEnStageRepository miseEnStageRepository,
                                     SelectionRepository selectionRepository,
                                     PreselectionRepository preselectionRepository,
                                     CandidatureRepository candidatureRepository,
                                     NotificationsRecrutement notifications) {
        this.miseEnStageRepository = miseEnStageRepository;
        this.selectionRepository = selectionRepository;
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.notifications = notifications;
    }

    public MiseEnStage executer(AnnulerMiseEnStageRequest request) {
        MiseEnStage miseEnStage = miseEnStageRepository
                .trouverParId(request.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(
                        request.getIdMiseStage()));

        LocalDateTime maintenant = LocalDateTime.now();
        miseEnStage.annuler(request.getIdAuteur(), maintenant, request.getMotif());
        miseEnStageRepository.sauvegarder(miseEnStage);

        Candidature candidature = candidatureDeLaMiseEnStage(miseEnStage);
        if (candidature != null
                && candidature.getStatutCandidature() == StatutCandidature.VALIDEE) {
            candidature.annuler(request.getIdAuteur(), maintenant, request.getMotif());
            candidatureRepository.sauvegarder(candidature);
        }

        notifications.notifierCandidatDeSelection(
                miseEnStage.getIdSelection(),
                NotificationsRecrutement.MISE_EN_STAGE_ANNULE,
                "Votre mise en stage est annulée. Motif : " + request.getMotif());

        return miseEnStage;
    }

    private Candidature candidatureDeLaMiseEnStage(MiseEnStage miseEnStage) {
        Selection selection = selectionRepository
                .trouverParId(miseEnStage.getIdSelection())
                .orElseThrow(() -> new SelectionIntrouvableException(
                        miseEnStage.getIdSelection()));
        Preselection preselection = preselectionRepository
                .trouverParId(selection.getIdPreselection())
                .orElseThrow(() -> new PreselectionIntrouvableException(
                        selection.getIdPreselection()));
        return candidatureRepository.trouverParId(preselection.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(
                        preselection.getIdCandidature()));
    }
}




