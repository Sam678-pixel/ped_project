package fonea.ped.infrastructure.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fonea.ped.useCase.useCaseOffres.UseCaseOffres.cloturerOffres.CloturerOffresUseCase;

/**
 * Tâche planifiée quotidienne de clôture des offres (RG-18).
 *
 * <p>Le cron est configurable par {@code ped.offre.cloture.cron}. La clôture
 * paresseuse ({@code ServiceClotureOffres}) reste le filet de sécurité : même
 * si cette tâche n'a pas encore tourné, une offre échue est close à sa
 * première lecture.</p>
 */
@Component
public class PlanificateurClotureOffres {

    private static final Logger LOG =
            LoggerFactory.getLogger(PlanificateurClotureOffres.class);

    private final CloturerOffresUseCase cloturerOffresUseCase;

    public PlanificateurClotureOffres(CloturerOffresUseCase cloturerOffresUseCase) {
        this.cloturerOffresUseCase = cloturerOffresUseCase;
    }

    @Scheduled(cron = "${ped.offre.cloture.cron:0 0 1 * * *}")
    public void cloturerLesOffresEchues() {
        try {
            int cloturees = cloturerOffresUseCase.executer();
            if (cloturees > 0) {
                LOG.info("{} offre(s) clôturée(s) automatiquement.", cloturees);
            }
        } catch (RuntimeException e) {
            // Une erreur de base ne doit pas arrêter la tâche suivante.
            LOG.error("Échec de la clôture automatique des offres.", e);
        }
    }
}
