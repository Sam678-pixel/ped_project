package fonea.ped.infrastructure.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fonea.ped.usecase.offres.CloturerOffresUseCase;

/**
 * TÃ¢che planifiÃ©e quotidienne de clÃ´ture des offres (RG-18).
 *
 * <p>Le cron est configurable par {@code ped.offre.cloture.cron}. La clÃ´ture
 * paresseuse ({@code ServiceClotureOffres}) reste le filet de sÃ©curitÃ© : mÃªme
 * si cette tÃ¢che n'a pas encore tournÃ©, une offre Ã©chue est close Ã  sa
 * premiÃ¨re lecture.</p>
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
                LOG.info("{} offre(s) clÃ´turÃ©e(s) automatiquement.", cloturees);
            }
        } catch (RuntimeException e) {
            // Une erreur de base ne doit pas arrÃªter la tÃ¢che suivante.
            LOG.error("Ã‰chec de la clÃ´ture automatique des offres.", e);
        }
    }
}


