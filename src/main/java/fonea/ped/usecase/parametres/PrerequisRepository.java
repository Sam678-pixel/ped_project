package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.PrerequisFormation;

public interface PrerequisRepository {
	PrerequisFormation sauvegarder(PrerequisFormation prerequis);
    Optional<PrerequisFormation> trouverParId(String idPrerequis);
    List<PrerequisFormation> trouverTous();
    boolean existeParId(String idPrerequis);
    String prochainId();
}

