package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.Critere;

public interface CritereRepository {
	Critere sauvegarder(Critere critere);
    Optional<Critere> trouverParId(String idCritere);
    List<Critere> trouverTous();
    boolean existeParId(String idCritere);
    String prochainId();
}

