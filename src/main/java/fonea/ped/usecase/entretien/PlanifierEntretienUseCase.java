package fonea.ped.usecase.entretien;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.CandidatureNonPreselectionneeException;
import fonea.ped.entity.exceptions.DateEntretienInvalideException;
import fonea.ped.entity.exceptions.EntretienDejaPlanifieException;
import fonea.ped.entity.exceptions.PreselectionIntrouvableException;
import fonea.ped.entity.exceptions.PreselectionNonValideeException;
import fonea.ped.entity.exceptions.SelectionDejaExistanteException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.recrutement.StatutEntretien;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.entretien.EntretienResponse;

/**
 * Planification de l'entretien d'un candidat prÃ©sÃ©lectionnÃ© par l'entreprise
 * (RG-39, RG-40).
 *
 * <p>Seuls les candidats prÃ©sÃ©lectionnÃ©s et validÃ©s sont concernÃ©s. La
 * sÃ©lection est crÃ©Ã©e {@code EN_ATTENTE} par cette planification ; elle sera
 * confirmÃ©e aprÃ¨s l'entretien (RG-41). Une notification est adressÃ©e au
 * candidat.</p>
 */
@Service
@Transactional
public class PlanifierEntretienUseCase {

    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final SelectionRepository selectionRepository;
    private final EntretienRepository entretienRepository;
    private final NotificationsRecrutement notifications;

    public PlanifierEntretienUseCase(PreselectionRepository preselectionRepository,
                                     CandidatureRepository candidatureRepository,
                                     SelectionRepository selectionRepository,
                                     EntretienRepository entretienRepository,
                                     NotificationsRecrutement notifications) {
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.selectionRepository = selectionRepository;
        this.entretienRepository = entretienRepository;
        this.notifications = notifications;
    }

    public EntretienResponse executer(PlanifierEntretienRequest request) {
        if (request.getDateHeure() == null) {
            throw new DateEntretienInvalideException(
                    "La date et l'heure de l'entretien sont obligatoires.");
        }
        if (!request.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new DateEntretienInvalideException(
                    "La date et l'heure de l'entretien doivent Ãªtre futures.");
        }
        if (request.getIdAuteur() == null || request.getIdAuteur().isBlank()) {
            throw new DateEntretienInvalideException(
                    "L'auteur de la planification est obligatoire.");
        }

        Preselection preselection = preselectionRepository
                .trouverParId(request.getIdPreselection())
                .orElseThrow(() -> new PreselectionIntrouvableException(
                        request.getIdPreselection()));

        if (!preselection.estValidee() || preselection.estPerimee(java.time.LocalDate.now())) {
            throw PreselectionNonValideeException.pourPreselection(
                    preselection.getIdPreselection());
        }
        if (preselection.getStatutPreselection() != StatutCandidature.PRESELECTIONNEE) {
            throw new CandidatureNonPreselectionneeException(
                    preselection.getIdCandidature(),
                    preselection.getStatutPreselection().name());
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

        Selection selection = selectionRepository
                .trouverParPreselection(preselection.getIdPreselection()).stream()
                .filter(candidate -> !candidate.estAnnulee())
                .findFirst()
                .orElseGet(() -> creerSelection(preselection));

        if (selection.estValidee()) {
            throw new SelectionDejaExistanteException(preselection.getIdPreselection());
        }

        List<Entretien> existants =
                entretienRepository.trouverParSelection(selection.getIdSelection());
        if (existants.stream().anyMatch(Entretien::estActif)) {
            throw new EntretienDejaPlanifieException(selection.getIdSelection());
        }

        Entretien entretien = new Entretien(
                entretienRepository.prochainId(),
                request.getDateHeure(),
                StatutEntretien.PLANIFIE,
                selection.getIdSelection(),
                request.getIdAuteur(),
                null);
        entretienRepository.sauvegarder(entretien);

        notifications.notifierCandidatDeSelection(
                selection.getIdSelection(),
                NotificationsRecrutement.ENTRETIEN_PLANIFIE,
                "Votre entretien est planifiÃ© le " + request.getDateHeure()
                        + ". Vous recevrez une notification en cas de report ou "
                        + "d'annulation.");

        return new EntretienResponse(
                entretien.getIdEntretien(),
                selection.getIdSelection(),
                preselection.getIdPreselection(),
                entretien.getDateHeure(),
                entretien.getStatut(),
                entretien.getIdAuteur(),
                entretien.getMotif());
    }

    private Selection creerSelection(Preselection preselection) {
        Selection selection = new Selection(
                selectionRepository.prochainId(),
                null,
                StatutCandidature.EN_ATTENTE,
                preselection.getIdPreselection());
        return selectionRepository.sauvegarder(selection);
    }
}




