package fonea.ped.usecase.contrat;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.insertion.Contrat;

public interface ContratRepository {
	
	Contrat sauvegarder(Contrat contrat);

    Optional<Contrat> trouverParId(String idContrat);

    List<Contrat> trouverTous();
    
    //public List<Contrat> trouverParTypeContrat(String id);
    
    public boolean existeParId(String id);
    
    boolean existeParInsertion(String idInsertion);
    
    public void supprimer(String id);

    Optional<Contrat> trouverParInsertion(String idInsertion);

    String prochainId();
	
}

