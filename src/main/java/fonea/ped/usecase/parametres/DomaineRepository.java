package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.Domaine;

public interface DomaineRepository {
    Domaine sauvegarder(Domaine domaine);
    Optional<Domaine> trouverParId(String idDomaine);
    List<Domaine> trouverTous();
    boolean existeParId(String idDomaine);
    String prochainId();
}

