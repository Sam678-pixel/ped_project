package fonea.ped.useCase.useCaseRecrutement.useCase.planifierEntretien;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.exceptions.CandidatureNonPreselectionneeException;
import fonea.ped.domain.exceptions.DateEntretienInvalideException;
import fonea.ped.domain.exceptions.EntretienDejaPlanifieException;
import fonea.ped.domain.exceptions.PreselectionIntrouvableException;
import fonea.ped.domain.exceptions.PreselectionNonValideeException;
import fonea.ped.domain.exceptions.SelectionDejaExistanteException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.domain.recrutement.StatutEntretien;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;
import fonea.ped.useCase.useCaseRecrutement.useCase.entretien.EntretienResponse;

/**
 * Planification de l'entretien d'un candidat présélectionné par l'entreprise
 * (RG-39, RG-40).
 *
 * <p>Seuls les candidats présélectionnés et validés sont concernés. La
 * sélection est créée {@code EN_ATTENTE} par cette planification ; elle sera
 * confirmée après l'entretien (RG-41). Une notification est adressée au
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
                    "La date et l'heure de l'entretien doivent être futures.");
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
                "Votre entretien est planifié le " + request.getDateHeure()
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
