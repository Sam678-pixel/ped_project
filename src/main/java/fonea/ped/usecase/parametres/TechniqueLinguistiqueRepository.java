package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.TechniqueLinguistique;

public interface TechniqueLinguistiqueRepository {

    TechniqueLinguistique sauvegarder(TechniqueLinguistique technique);

    Optional<TechniqueLinguistique> trouverParId(String idTechniqueLinguistique);

    List<TechniqueLinguistique> trouverTous();

    boolean existeParId(String idTechniqueLinguistique);

    String prochainId();
}
