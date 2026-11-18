package fonea.ped.useCase.useCaseOffres.UseCaseOffres.soumettreOffre;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/** Brouillon → En_attente (RG-10). */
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
