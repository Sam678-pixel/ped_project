package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.Poste;

public interface PosteRepository {
    Poste sauvegarder(Poste poste);
    Optional<Poste> trouverParId(String idPoste);
    List<Poste> trouverTous();
    boolean existeParId(String idPoste);
    String prochainId();
}

