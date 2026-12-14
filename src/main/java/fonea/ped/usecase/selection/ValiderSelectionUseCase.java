package fonea.ped.usecase.selection;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.CandidatureNonPreselectionneeException;
import fonea.ped.entity.exceptions.EntretienNonPlanifieException;
import fonea.ped.entity.exceptions.PreselectionIntrouvableException;
import fonea.ped.entity.exceptions.PreselectionNonValideeException;
import fonea.ped.entity.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.entity.exceptions.SelectionDejaExistanteException;
import fonea.ped.entity.exceptions.SelectionIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

/**
 * Validation de la sélection d'un candidat par l'entreprise, après entretien
 * (RG-39, RG-41).
 *
 * <p>La sélection doit avoir été préparée par la planification d'un entretien
 * actif. Une fois confirmée, le candidat passe {@code SELECTIONNEE}, la
 * présélection suit, et l'agent FONEA qui a présélectionné le candidat est
 * notifié : la liste des sélectionnés lui est alors accessible.</p>
 */
@Service
@Transactional
public class ValiderSelectionUseCase {

    private final SelectionRepository selectionRepository;
    private final EntretienRepository entretienRepository;
    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final NotificationsRecrutement notifications;

    public ValiderSelectionUseCase(SelectionRepository selectionRepository,
                                   EntretienRepository entretienRepository,
                                   PreselectionRepository preselectionRepository,
                                   CandidatureRepository candidatureRepository,
                                   NotificationsRecrutement notifications) {
        this.selectionRepository = selectionRepository;
        this.entretienRepository = entretienRepository;
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.notifications = notifications;
    }

    public ValiderSelectionResponse executer(ValiderSelectionRequest request) {
        Selection selection = selectionRepository.trouverParId(request.getIdSelection())
                .orElseThrow(() -> new SelectionIntrouvableException(
                        request.getIdSelection()));

        if (selection.estAnnulee()) {
            throw new SelectionDejaAnnuleeException(selection.getIdSelection());
        }
        if (selection.estValidee()) {
            throw new SelectionDejaExistanteException(selection.getIdPreselection());
        }

        boolean entretienActif = entretienRepository
                .trouverParSelection(selection.getIdSelection()).stream()
                .anyMatch(Entretien::estActif);
        if (!entretienActif) {
            throw new EntretienNonPlanifieException(selection.getIdSelection());
        }

        Preselection preselection = preselectionRepository
                .trouverParId(selection.getIdPreselection())
                .orElseThrow(() -> new PreselectionIntrouvableException(
                        selection.getIdPreselection()));
        if (!preselection.estValidee()
                || preselection.estPerimee(java.time.LocalDate.now())
                || preselection.getStatutPreselection()
                        != StatutCandidature.PRESELECTIONNEE) {
            throw PreselectionNonValideeException.pourPreselection(
                    preselection.getIdPreselection());
        }

        Candidature candidature = candidatureRepository
                .trouverParId(preselection.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(
                        preselection.getIdCandidature()));
        if (candidature.getStatutCandidature() != StatutCandidature.PRESELECTIONNEE) {
            throw new CandidatureNonPreselectionneeException(
                    candidature.getIdCandidature(),
                    candidature.getStatutCandidature().name());
        }

        selection.confirmer();
        selectionRepository.sauvegarder(selection);

        preselection.changerStatut(StatutCandidature.SELECTIONNEE);
        preselectionRepository.sauvegarder(preselection);

        candidature.changerStatut(StatutCandidature.SELECTIONNEE);
        candidatureRepository.sauvegarder(candidature);

        notifications.notifierAgentDePreselection(
                preselection.getIdPreselection(),
                NotificationsRecrutement.SELECTION_VALIDEE,
                "Le candidat " + candidature.getIdCandidature()
                        + " a été sélectionné par l'entreprise après entretien.");

        return new ValiderSelectionResponse(
                selection.getIdSelection(),
                selection.getDateSelection(),
                selection.getStatutSelection(),
                preselection.getIdPreselection(),
                candidature.getIdCandidature());
    }
}



