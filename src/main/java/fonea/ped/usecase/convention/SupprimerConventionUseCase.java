package fonea.ped.usecase.convention;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.ResiliationMotif;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.entity.exceptions.SuppressionConventionImpossibleException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.offres.OffreRepository;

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

    public SupprimerConventionUseCase(ConventionRepository conventionRepository,
                                      OffreRepository offreRepository) {
        this.conventionRepository = conventionRepository;
        this.offreRepository = offreRepository;
    }

    public void executer(String idConvention) {
        Convention convention = conventionRepository.trouverParId(idConvention)
                .orElseThrow(() -> new ConventionIntrouvableException(idConvention));

        List<OffresStages> offres = offreRepository.trouverParConvention(idConvention);
        if (!offres.isEmpty()) {
            throw new SuppressionConventionImpossibleException(idConvention, offres.size());
        }

        for (Resiliation resiliation : conventionRepository.trouverResiliationsParConvention(idConvention)) {
            for (ResiliationMotif liaison :
                    conventionRepository.trouverMotifsParResiliation(
                            resiliation.getIdResiliation())) {
                conventionRepository.supprimerResiliationMotif(
                        liaison.getIdResiliation(), liaison.getIdMotifResiliation());
            }
            conventionRepository.supprimerResiliation(resiliation.getIdResiliation());
        }

        conventionRepository.supprimer(convention.getIdConvention());
    }
}


