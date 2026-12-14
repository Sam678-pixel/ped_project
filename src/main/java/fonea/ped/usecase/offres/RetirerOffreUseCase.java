package fonea.ped.usecase.offres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.recrutement.MotifsCandidature;
import fonea.ped.usecase.candidature.AnnulationCandidaturesService;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;

/** Publiee ou Suspendue â†’ Retiree, avec annulation des candidatures (RG-17, RG-27). */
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



