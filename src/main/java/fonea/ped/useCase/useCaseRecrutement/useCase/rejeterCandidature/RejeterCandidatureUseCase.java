package fonea.ped.useCase.useCaseRecrutement.useCase.rejeterCandidature;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

/**
 * Rejet d'une candidature par FONEA après vérification de la recevabilité
 * (RG-23). L'auteur, la date et le motif sont conservés (§1.2) et le diplômé
 * est notifié du rejet (RG-57).
 */
@Service
@Transactional
public class RejeterCandidatureUseCase {

    private final CandidatureRepository candidatureRepository;
    private final NotificationsRecrutement notifications;

    public RejeterCandidatureUseCase(CandidatureRepository candidatureRepository,
                                     NotificationsRecrutement notifications) {
        this.candidatureRepository = candidatureRepository;
        this.notifications = notifications;
    }

    public Candidature executer(RejeterCandidatureRequest request) {
        Candidature candidature = candidatureRepository
                .trouverParId(request.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(
                        request.getIdCandidature()));

        candidature.rejeter(request.getIdAuteur(), LocalDateTime.now(), request.getMotif());
        Candidature enregistree = candidatureRepository.sauvegarder(candidature);

        notifications.notifierCandidatDeCandidature(
                enregistree.getIdCandidature(),
                NotificationsRecrutement.CANDIDATURE_REJETEE,
                "Votre candidature a été rejetée. Motif : " + enregistree.getMotifRejet());

        return enregistree;
    }
}
