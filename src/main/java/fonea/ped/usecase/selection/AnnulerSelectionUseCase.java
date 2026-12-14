package fonea.ped.usecase.selection;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.PreselectionIntrouvableException;
import fonea.ped.entity.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.entity.exceptions.SelectionIntrouvableException;
import fonea.ped.entity.exceptions.SelectionNonAnnulableException;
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
 * Annulation d'une sélection par l'entreprise (RG-28).
 *
 * <p>On annule, on ne supprime pas : la sélection et la candidature conservent
 * l'auteur, la date et le motif (RG-29). L'entretien encore actif est annulé et
 * le candidat est notifié. Une sélection déjà suivie d'une mise en stage n'est
 * pas annulable par l'entreprise : l'annulation relève alors de FONEA.</p>
 */
@Service
@Transactional
public class AnnulerSelectionUseCase {

    private final SelectionRepository selectionRepository;
    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final EntretienRepository entretienRepository;
    private final NotificationsRecrutement notifications;

    public AnnulerSelectionUseCase(SelectionRepository selectionRepository,
                                   PreselectionRepository preselectionRepository,
                                   CandidatureRepository candidatureRepository,
                                   EntretienRepository entretienRepository,
                                   NotificationsRecrutement notifications) {
        this.selectionRepository = selectionRepository;
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.entretienRepository = entretienRepository;
        this.notifications = notifications;
    }

    public Selection executer(AnnulerSelectionRequest request) {
        Selection selection = selectionRepository.trouverParId(request.getIdSelection())
                .orElseThrow(() -> new SelectionIntrouvableException(
                        request.getIdSelection()));

        if (selection.estAnnulee()) {
            throw new SelectionDejaAnnuleeException(selection.getIdSelection());
        }

        Preselection preselection = preselectionRepository
                .trouverParId(selection.getIdPreselection())
                .orElseThrow(() -> new PreselectionIntrouvableException(
                        selection.getIdPreselection()));
        Candidature candidature = candidatureRepository
                .trouverParId(preselection.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(
                        preselection.getIdCandidature()));

        if (candidature.getStatutCandidature() == StatutCandidature.VALIDEE) {
            throw new SelectionNonAnnulableException(
                    selection.getIdSelection(),
                    "le candidat est déjà en stage ; l'annulation relève de FONEA.");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        selection.annuler(request.getIdAuteur(), maintenant, request.getMotif());
        selectionRepository.sauvegarder(selection);

        List<Entretien> entretiens =
                entretienRepository.trouverParSelection(selection.getIdSelection());
        for (Entretien entretien : entretiens) {
            if (!entretien.estActif()) {
                continue;
            }
            entretien.annuler(request.getIdAuteur(), request.getMotif());
            entretienRepository.sauvegarder(entretien);
            notifications.notifierCandidatDeSelection(
                    selection.getIdSelection(),
                    NotificationsRecrutement.ENTRETIEN_ANNULE,
                    "Votre entretien est annulé. Motif : " + request.getMotif());
        }

        if (candidature.getStatutCandidature() == StatutCandidature.SELECTIONNEE) {
            candidature.annuler(request.getIdAuteur(), maintenant, request.getMotif());
            candidatureRepository.sauvegarder(candidature);
        }

        return selection;
    }
}



