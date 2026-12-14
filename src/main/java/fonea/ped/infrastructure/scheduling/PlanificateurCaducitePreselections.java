package fonea.ped.infrastructure.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fonea.ped.usecase.preselection.CaducitePreselectionsUseCase;

/**
 * TÃ¢che planifiÃ©e quotidienne de caducitÃ© des prÃ©sÃ©lections (RG-38).
 *
 * <p>Le cron est configurable par {@code ped.preselection.caducite.cron}.</p>
 */
@Component
public class PlanificateurCaducitePreselections {

    private static final Logger LOG =
            LoggerFactory.getLogger(PlanificateurCaducitePreselections.class);

    private final CaducitePreselectionsUseCase caducitePreselectionsUseCase;

    public PlanificateurCaducitePreselections(
            CaducitePreselectionsUseCase caducitePreselectionsUseCase) {
        this.caducitePreselectionsUseCase = caducitePreselectionsUseCase;
    }

    @Scheduled(cron = "${ped.preselection.caducite.cron:0 30 1 * * *}")
    public void executer() {
        int caduques = caducitePreselectionsUseCase.executer();
        if (caduques > 0) {
            LOG.info("CaducitÃ© RG-38 : {} prÃ©sÃ©lection(s) passÃ©e(s) Ã  CADUQUE.", caduques);
        }
    }
}


