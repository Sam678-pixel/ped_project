package fonea.ped.usecase.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Notification;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.notification.DiffusionNotifications;
import fonea.ped.usecase.notification.NotificationRepository;

/**
 * Notifications internes du recrutement (RG-40, RG-41, RG-57).
 *
 * <p>Les notifications sont générées par le système : le candidat est averti
 * de la planification, du report ou de l'annulation de son entretien, du rejet
 * de sa candidature, de la caducité de sa présélection et des décisions de
 * sélection, de stage et de contrat ; l'agent FONEA qui a présélectionné le
 * candidat est averti de la validation de la sélection. Chaque notification
 * persistée est diffusée en temps réel vers le client web ou mobile.</p>
 */
@Service
public class NotificationsRecrutement {

    public static final String OFFRE_PUBLIEE = "OFFRE_PUBLIEE";
    public static final String CANDIDATURE_REJETEE = "CANDIDATURE_REJETEE";
    public static final String PRESELECTION_CADUQUE = "PRESELECTION_CADUQUE";
    public static final String ENTRETIEN_PLANIFIE = "ENTRETIEN_PLANIFIE";
    public static final String ENTRETIEN_REPORTE = "ENTRETIEN_REPORTE";
    public static final String ENTRETIEN_ANNULE = "ENTRETIEN_ANNULE";
    public static final String SELECTION_VALIDEE = "SELECTION_VALIDEE";
    public static final String MISE_EN_STAGE = "MISE_EN_STAGE";
    public static final String MISE_EN_STAGE_ANNULE = "MISE_EN_STAGE_ANNULE";
    public static final String CONTRAT_PROPOSE = "CONTRAT_PROPOSE";
    public static final String CONTRAT_ACCEPTE = "CONTRAT_ACCEPTE";
    public static final String CONTRAT_REFUSE = "CONTRAT_REFUSE";

    private static final Logger JOURNAL =
            LoggerFactory.getLogger(NotificationsRecrutement.class);

    private final SelectionRepository selectionRepository;
    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final DiplomeRepository diplomeRepository;
    private final AgentFoneaRepository agentFoneaRepository;
    private final NotificationRepository notificationRepository;
    private final DiffusionNotifications diffusion;

    public NotificationsRecrutement(SelectionRepository selectionRepository,
                                    PreselectionRepository preselectionRepository,
                                    CandidatureRepository candidatureRepository,
                                    DiplomeRepository diplomeRepository,
                                    AgentFoneaRepository agentFoneaRepository,
                                    NotificationRepository notificationRepository,
                                    DiffusionNotifications diffusion) {
        this.selectionRepository = selectionRepository;
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.diplomeRepository = diplomeRepository;
        this.agentFoneaRepository = agentFoneaRepository;
        this.notificationRepository = notificationRepository;
        this.diffusion = diffusion;
    }

    /** Avertit tous les diplômés (ex: publication d'une nouvelle offre RG-15, RG-22). */
    public void notifierTousLesDiplomes(String type, String message) {
        diplomeRepository.trouverTous().stream()
                .map(Diplome::getIdUtilisateur)
                .forEach(idUtilisateur -> enregistrer(idUtilisateur, type, message));
    }

    /** Avertit le candidat concerné par une sélection (RG-40). */
    public void notifierCandidatDeSelection(String idSelection, String type,
                                            String message) {
        selectionRepository.trouverParId(idSelection)
                .flatMap(selection -> preselectionRepository
                        .trouverParId(selection.getIdPreselection()))
                .flatMap(preselection -> candidatureRepository
                        .trouverParId(preselection.getIdCandidature()))
                .flatMap(candidature -> diplomeRepository
                        .trouverParId(candidature.getIdDiplome()))
                .map(Diplome::getIdUtilisateur)
                .ifPresent(idUtilisateur ->
                        enregistrer(idUtilisateur, type, message));
    }

    /** Avertit le candidat concerné par une présélection (RG-40). */
    public void notifierCandidatDePreselection(String idPreselection, String type,
                                               String message) {
        preselectionRepository.trouverParId(idPreselection)
                .map(Preselection::getIdCandidature)
                .ifPresent(idCandidature ->
                        notifierCandidatDeCandidature(idCandidature, type, message));
    }

    /** Avertit le diplômé d'un changement de statut de sa candidature (RG-25, RG-38). */
    public void notifierCandidatDeCandidature(String idCandidature, String type,
                                              String message) {
        candidatureRepository.trouverParId(idCandidature)
                .flatMap(candidature -> diplomeRepository
                        .trouverParId(candidature.getIdDiplome()))
                .map(Diplome::getIdUtilisateur)
                .ifPresent(idUtilisateur ->
                        enregistrer(idUtilisateur, type, message));
    }

    /** Avertit l'agent FONEA qui a présélectionné le candidat (RG-41). */
    public void notifierAgentDePreselection(String idPreselection, String type,
                                            String message) {
        preselectionRepository.trouverParId(idPreselection)
                .map(Preselection::getIdAgent)
                .flatMap(agentFoneaRepository::trouverParId)
                .map(AgentFonea::getIdUtilisateur)
                .ifPresent(idUtilisateur ->
                        enregistrer(idUtilisateur, type, message));
    }

    /**
     * Avertit l'agent FONEA qui a présélectionné le candidat d'une sélection.
     */
    public void notifierAgentDeSelection(String idSelection, String type,
                                         String message) {
        selectionRepository.trouverParId(idSelection)
                .map(Selection::getIdPreselection)
                .ifPresent(idPreselection ->
                        notifierAgentDePreselection(idPreselection, type, message));
    }

    private void enregistrer(String idUtilisateur, String type, String message) {
        if (idUtilisateur == null || idUtilisateur.isBlank()
                || message == null || message.isBlank()) {
            return;
        }
        try {
            Notification notification = new Notification(
                    notificationRepository.prochainId(), type, message, idUtilisateur);
            notificationRepository.sauvegarder(notification);
            diffusion.publier(idUtilisateur, notification);
        } catch (RuntimeException e) {
            // Une notification ne doit jamais faire échouer l'opération métier.
            JOURNAL.warn("Notification {} non enregistrée pour {} : {}",
                    type, idUtilisateur, e.getMessage());
        }
    }
}



