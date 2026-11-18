package fonea.ped.useCase.useCaseRecrutement.useCase.reporterEntretien;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.DateEntretienInvalideException;
import fonea.ped.domain.exceptions.EntretienIntrouvableException;
import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;
import fonea.ped.useCase.useCaseRecrutement.useCase.entretien.EntretienResponse;

/**
 * Report de l'entretien à un nouveau jour et une nouvelle heure (RG-40).
 * Le candidat reçoit une nouvelle notification.
 */
@Service
@Transactional
public class ReporterEntretienUseCase {

    private final EntretienRepository entretienRepository;
    private final SelectionRepository selectionRepository;
    private final NotificationsRecrutement notifications;

    public ReporterEntretienUseCase(EntretienRepository entretienRepository,
                                    SelectionRepository selectionRepository,
                                    NotificationsRecrutement notifications) {
        this.entretienRepository = entretienRepository;
        this.selectionRepository = selectionRepository;
        this.notifications = notifications;
    }

    public EntretienResponse executer(ReporterEntretienRequest request) {
        if (request.getDateHeure() == null) {
            throw new DateEntretienInvalideException(
                    "La nouvelle date et l'heure de l'entretien sont obligatoires.");
        }
        if (!request.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new DateEntretienInvalideException(
                    "La nouvelle date et l'heure de l'entretien doivent être futures.");
        }

        Entretien entretien = entretienRepository.trouverParId(request.getIdEntretien())
                .orElseThrow(() -> new EntretienIntrouvableException(
                        request.getIdEntretien()));

        entretien.reporter(request.getDateHeure(), request.getIdAuteur(),
                request.getMotif());
        entretienRepository.sauvegarder(entretien);

        notifications.notifierCandidatDeSelection(
                entretien.getIdSelection(),
                NotificationsRecrutement.ENTRETIEN_REPORTE,
                "Votre entretien est reporté au " + entretien.getDateHeure() + ".");

        String idPreselection = selectionRepository
                .trouverParId(entretien.getIdSelection())
                .map(Selection::getIdPreselection)
                .orElse(null);

        return new EntretienResponse(
                entretien.getIdEntretien(),
                entretien.getIdSelection(),
                idPreselection,
                entretien.getDateHeure(),
                entretien.getStatut(),
                entretien.getIdAuteur(),
                entretien.getMotif());
    }
}
