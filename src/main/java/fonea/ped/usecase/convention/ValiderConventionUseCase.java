package fonea.ped.usecase.convention;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.exceptions.ConventionDejaResilieeException;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.usecase.convention.ConventionRepository;

/**
 * Cas d'usage « le FONEA valide la convention signée par l'entreprise ».
 *
 * <p>Une convention est {@code ACTIVE} dès son enregistrement (RG-02) et il
 * n'existe plus de statut suspendu (section 1.3). Ce cas d'usage est donc
 * idempotent : il ne fait rien sur une convention déjà active et refuse une
 * convention résiliée.</p>
 */
@Service
@Transactional
public class ValiderConventionUseCase {

    private final ConventionRepository conventionRepository;

    public ValiderConventionUseCase(ConventionRepository conventionRepository) {
        this.conventionRepository = conventionRepository;
    }

    public ValiderConventionResponse executer(ValiderConventionRequest request) {

        Convention convention = conventionRepository.trouverParId(request.getIdConvention())
                .orElseThrow(() -> new ConventionIntrouvableException(request.getIdConvention()));

        if (convention.getStatutConvention() == StatutConvention.RESILIEE) {
            throw new ConventionDejaResilieeException(convention.getIdConvention());
        }

        // Idempotent : valider une convention déjà active ne casse rien.
        if (convention.getStatutConvention() != StatutConvention.ACTIVE) {
            convention.activer();
            conventionRepository.sauvegarder(convention);
        }

        return new ValiderConventionResponse(
                convention.getIdConvention(),
                convention.getStatutConvention(),
                convention.getDateEffet());
    }
}


