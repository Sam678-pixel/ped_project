package fonea.ped.usecase.convention;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.convention.model.Motif;


public interface MotifRepository {
	Motif sauvegarder(Motif motif);

    Optional<Motif> trouverParId(String idMotif);

    List<Motif> trouverTous();

    boolean existeParId(String idMotif);

    String prochainId();
}

