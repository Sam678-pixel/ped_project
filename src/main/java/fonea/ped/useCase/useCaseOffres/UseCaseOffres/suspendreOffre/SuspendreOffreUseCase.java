package fonea.ped.useCase.useCaseOffres.UseCaseOffres.suspendreOffre;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/** Publiee → Suspendue (RG-16). */
@Service
@Transactional
public class SuspendreOffreUseCase {

    private final OffreRepository offreRepository;

    public SuspendreOffreUseCase(OffreRepository offreRepository) {
        this.offreRepository = offreRepository;
    }

    public OffresStages executer(String idOffre, int version, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        int versionAttendue = offre.getVersion();
        offre.suspendre(idActeur);
        return offreRepository.mettreAJour(offre, versionAttendue);
    }
}
