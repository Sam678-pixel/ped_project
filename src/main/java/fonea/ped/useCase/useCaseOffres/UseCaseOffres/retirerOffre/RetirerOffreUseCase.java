package fonea.ped.useCase.useCaseOffres.UseCaseOffres.retirerOffre;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.recrutement.MotifsCandidature;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.AnnulationCandidaturesService;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/** Publiee ou Suspendue → Retiree, avec annulation des candidatures (RG-17, RG-27). */
@Service
@Transactional
public class RetirerOffreUseCase {

    private final OffreRepository offreRepository;
    private final AnnulationCandidaturesService annulationCandidatures;

    public RetirerOffreUseCase(OffreRepository offreRepository,
                               AnnulationCandidaturesService annulationCandidatures) {
        this.offreRepository = offreRepository;
        this.annulationCandidatures = annulationCandidatures;
    }

    public RetirerOffreResultat executer(String idOffre, int version, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        int versionAttendue = offre.getVersion();
        offre.retirer(idActeur);
        offreRepository.mettreAJour(offre, versionAttendue);
        int candidaturesAnnulees = annulationCandidatures.annulerJusquaPreselection(
                idOffre, MotifsCandidature.OFFRE_RETIREE);
        return new RetirerOffreResultat(offre, candidaturesAnnulees);
    }

    public record RetirerOffreResultat(OffresStages offre, int candidaturesAnnulees) {
    }
}
