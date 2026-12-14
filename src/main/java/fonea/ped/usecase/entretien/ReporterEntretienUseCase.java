package fonea.ped.usecase.entretien;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.DateEntretienInvalideException;
import fonea.ped.entity.exceptions.EntretienIntrouvableException;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.entretien.EntretienResponse;

/**
 * Report de l'entretien Ã  un nouveau jour et une nouvelle heure (RG-40).
 * Le candidat reÃ§oit une nouvelle notification.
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
                    "La nouvelle date et l'heure de l'entretien doivent Ãªtre futures.");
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
                "Votre entretien est reportÃ© au " + entretien.getDateHeure() + ".");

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



