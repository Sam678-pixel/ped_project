package fonea.ped.usecase.offres;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.usecase.offres.OffreRepository;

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


