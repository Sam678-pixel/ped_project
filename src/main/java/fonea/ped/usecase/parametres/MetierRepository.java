package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.Metier;

public interface MetierRepository {
    Metier sauvegarder(Metier metier);
    
    Optional<Metier> trouverParId(String idMetier);
    
    List<Metier> trouverTous();
    
    boolean existeParId(String idMetier);
    String prochainId();
}


