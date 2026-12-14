package fonea.ped.infrastructure.stockage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.StockageOffres;

/**
 * Crée au démarrage les répertoires manquants des offres déjà en base
 * (RG-59). L'opération est idempotente : un répertoire existant n'est pas
 * modifié. Une erreur est journalisée sans interrompre le démarrage.
 */
@Component
public class InitialisationRepertoiresOffres {

    private static final Logger LOG =
            LoggerFactory.getLogger(InitialisationRepertoiresOffres.class);

    private final OffreRepository offreRepository;
    private final StockageOffres stockageOffres;

    public InitialisationRepertoiresOffres(OffreRepository offreRepository,
                                           StockageOffres stockageOffres) {
        this.offreRepository = offreRepository;
        this.stockageOffres = stockageOffres;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void creerRepertoiresManquants() {
        for (OffresStages offre : offreRepository.trouverToutes()) {
            try {
                stockageOffres.creerRepertoireOffre(offre.getIntitule(), offre.getIdOffre());
            } catch (RuntimeException e) {
                LOG.warn("Répertoire non créé pour l'offre {} : {}",
                        offre.getIdOffre(), e.getMessage());
            }
        }
    }
}


