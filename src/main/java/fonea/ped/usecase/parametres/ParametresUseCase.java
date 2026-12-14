package fonea.ped.usecase.parametres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'usage et orchestration liÃ©s aux donnÃ©es paramÃ¨trables :
 * compÃ©tences, secteurs, critÃ¨res et domaines.
 */
@Service
@Transactional
public class ParametresUseCase {

    private final CompetenceRepository competenceRepository;
    private final SecteurRepository secteurRepository;
    private final CritereRepository critereRepository;
    private final DomaineRepository domaineRepository;

    public ParametresUseCase(CompetenceRepository competenceRepository,
                             SecteurRepository secteurRepository,
                             CritereRepository critereRepository,
                             DomaineRepository domaineRepository) {
        this.competenceRepository = competenceRepository;
        this.secteurRepository = secteurRepository;
        this.critereRepository = critereRepository;
        this.domaineRepository = domaineRepository;
    }
}
