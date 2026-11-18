package fonea.ped.useCase.useCaseOffres.UseCaseOffres.service;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.exceptions.ConflitVersionException;
import fonea.ped.domain.exceptions.OffreIntrouvableException;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;

/** Petites opérations communes aux cas d'usage du cycle de vie d'une offre. */
public final class OffreSupport {

    private OffreSupport() {
    }

    public static OffresStages charger(OffreRepository repository, String idOffre) {
        return repository.trouverParId(idOffre)
                .orElseThrow(() -> new OffreIntrouvableException(idOffre));
    }

    public static void exigerVersion(OffresStages offre, int versionFournie) {
        if (offre.getVersion() != versionFournie) {
            throw new ConflitVersionException(
                    offre.getIdOffre(), versionFournie, offre.getVersion());
        }
    }
}
