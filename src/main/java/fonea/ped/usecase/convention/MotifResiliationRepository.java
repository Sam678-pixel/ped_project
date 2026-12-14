package fonea.ped.usecase.convention;


import java.util.List;
import java.util.Optional;

import fonea.ped.entity.convention.model.MotifResiliation;

public interface MotifResiliationRepository {

    MotifResiliation sauvegarder(MotifResiliation motif);

    Optional<MotifResiliation> trouverParId(String idMotifResiliation);

    List<MotifResiliation> trouverTous();

    boolean existeParId(String idMotifResiliation);

    String prochainId();
}

