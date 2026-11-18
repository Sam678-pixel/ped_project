package fonea.ped.useCase.UseCaseConvention.useCase.supprimerConvention;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.convention.model.Convention;
import fonea.ped.domain.convention.model.Resiliation;
import fonea.ped.domain.convention.model.ResiliationMotif;
import fonea.ped.domain.exceptions.ConventionIntrouvableException;
import fonea.ped.domain.exceptions.SuppressionConventionImpossibleException;
import fonea.ped.useCase.UseCaseConvention.ports.ConventionRepository;
import fonea.ped.useCase.UseCaseConvention.ports.ResiliationMotifRepository;
import fonea.ped.useCase.UseCaseConvention.ports.ResiliationRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/**
 * Suppression d'une convention (RG-08) : refusée si des offres y sont
 * rattachées, quel que soit leur statut.
 *
 * <p>Lorsque la convention a été résiliée sans offre liée, ses traces de
 * résiliation sont supprimées avant la convention pour respecter l'intégrité
 * référentielle.</p>
 */
@Service
@Transactional
public class SupprimerConventionUseCase {

    private final ConventionRepository conventionRepository;
    private final OffreRepository offreRepository;
    private final ResiliationRepository resiliationRepository;
    private final ResiliationMotifRepository resiliationMotifRepository;

    public SupprimerConventionUseCase(ConventionRepository conventionRepository,
                                      OffreRepository offreRepository,
                                      ResiliationRepository resiliationRepository,
                                      ResiliationMotifRepository resiliationMotifRepository) {
        this.conventionRepository = conventionRepository;
        this.offreRepository = offreRepository;
        this.resiliationRepository = resiliationRepository;
        this.resiliationMotifRepository = resiliationMotifRepository;
    }

    public void executer(String idConvention) {
        Convention convention = conventionRepository.trouverParId(idConvention)
                .orElseThrow(() -> new ConventionIntrouvableException(idConvention));

        List<OffresStages> offres = offreRepository.trouverParConvention(idConvention);
        if (!offres.isEmpty()) {
            throw new SuppressionConventionImpossibleException(idConvention, offres.size());
        }

        for (Resiliation resiliation : resiliationRepository.trouverParConvention(idConvention)) {
            for (ResiliationMotif liaison :
                    resiliationMotifRepository.trouverParResiliation(
                            resiliation.getIdResiliation())) {
                resiliationMotifRepository.supprimer(
                        liaison.getIdResiliation(), liaison.getIdMotifResiliation());
            }
            resiliationRepository.supprimer(resiliation.getIdResiliation());
        }

        conventionRepository.supprimer(convention.getIdConvention());
    }
}
