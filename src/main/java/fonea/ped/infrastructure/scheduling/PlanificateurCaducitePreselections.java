package fonea.ped.infrastructure.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fonea.ped.useCase.useCaseRecrutement.useCase.caducite.CaducitePreselectionsUseCase;

/**
 * Tâche planifiée quotidienne de caducité des présélections (RG-38).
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
            LOG.info("Caducité RG-38 : {} présélection(s) passée(s) à CADUQUE.", caduques);
        }
    }
}
