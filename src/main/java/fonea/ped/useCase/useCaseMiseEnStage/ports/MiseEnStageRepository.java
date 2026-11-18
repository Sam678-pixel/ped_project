package fonea.ped.useCase.useCaseMiseEnStage.ports;

import java.util.List;
import java.util.Optional;

import fonea.ped.domain.MiseEnStage.MiseEnStage;

public interface MiseEnStageRepository {
	
	MiseEnStage sauvegarder(MiseEnStage miseEnStage);

    Optional<MiseEnStage> trouverParId(String idMiseStage);

    List<MiseEnStage> trouverToutes();
    
    long compterStagesEnCours();
    
    public List<MiseEnStage> trouverParEntreprise(String idEntreprise);

    List<MiseEnStage> trouverParDiplome(String idDiplome);

    Optional<MiseEnStage> trouverStageActifParDiplome(String idDiplome);

    Optional<MiseEnStage> trouverParSelection(String idSelection);

    boolean existeParSelection(String idSelection);
    
    public boolean existeParId(String id) ;
    
    public void supprimer(String id);

    String prochainId();
}
