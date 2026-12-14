package fonea.ped.usecase.offres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;

/** Publiee â†’ Suspendue (RG-16). */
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



