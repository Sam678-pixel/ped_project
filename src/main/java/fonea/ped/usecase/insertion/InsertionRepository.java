package fonea.ped.usecase.insertion;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.insertion.Insertion;

public interface InsertionRepository {
	
	Insertion sauvegarder(Insertion insertion);

    Optional<Insertion> trouverParId(String idInsertion);

    List<Insertion> trouverToutes();
    
    long compterInsertions();
    
    List<Insertion> trouverParPoste(String idPoste);

    Optional<Insertion> trouverParMiseEnStage(String idMiseStage);

    boolean existeParMiseEnStage(String idMiseStage);
    
    public boolean existeParId(String id);
    
    public void supprimer(String id);

    String prochainId();
}

