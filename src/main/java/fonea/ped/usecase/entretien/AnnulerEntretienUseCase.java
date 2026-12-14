package fonea.ped.usecase.entretien;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.EntretienIntrouvableException;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.entretien.EntretienResponse;

/**
 * Annulation de l'entretien par l'entreprise : l'auteur, la date et le motif
 * sont conservÃ©s et le candidat est notifiÃ© (RG-29, RG-40).
 */
@Service
@Transactional
public class AnnulerEntretienUseCase {

    private final EntretienRepository entretienRepository;
    private final SelectionRepository selectionRepository;
    private final NotificationsRecrutement notifications;

    public AnnulerEntretienUseCase(EntretienRepository entretienRepository,
                                   SelectionRepository selectionRepository,
                                   NotificationsRecrutement notifications) {
        this.entretienRepository = entretienRepository;
        this.selectionRepository = selectionRepository;
        this.notifications = notifications;
    }

    public EntretienResponse executer(AnnulerEntretienRequest request) {
        Entretien entretien = entretienRepository.trouverParId(request.getIdEntretien())
                .orElseThrow(() -> new EntretienIntrouvableException(
                        request.getIdEntretien()));

        entretien.annuler(request.getIdAuteur(), request.getMotif());
        entretienRepository.sauvegarder(entretien);

        notifications.notifierCandidatDeSelection(
                entretien.getIdSelection(),
                NotificationsRecrutement.ENTRETIEN_ANNULE,
                "Votre entretien est annulÃ©. Motif : " + entretien.getMotif());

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



