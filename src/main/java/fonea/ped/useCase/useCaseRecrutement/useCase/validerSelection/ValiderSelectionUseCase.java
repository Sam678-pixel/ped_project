package fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.exceptions.CandidatureNonPreselectionneeException;
import fonea.ped.domain.exceptions.EntretienNonPlanifieException;
import fonea.ped.domain.exceptions.PreselectionIntrouvableException;
import fonea.ped.domain.exceptions.PreselectionNonValideeException;
import fonea.ped.domain.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.domain.exceptions.SelectionDejaExistanteException;
import fonea.ped.domain.exceptions.SelectionIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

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
