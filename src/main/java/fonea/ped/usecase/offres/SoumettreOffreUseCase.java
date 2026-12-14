package fonea.ped.usecase.offres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;

/** Brouillon â†’ En_attente (RG-10). */
@Service
@Transactional
public class SoumettreOffreUseCase {

    private final OffreRepository offreRepository;

    public SoumettreOffreUseCase(OffreRepository offreRepository) {
        this.offreRepository = offreRepository;
    }

    public OffresStages executer(String idOffre, int version, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        int versionAttendue = offre.getVersion();
        offre.soumettre(idActeur);
        return offreRepository.mettreAJour(offre, versionAttendue);
    }
}



