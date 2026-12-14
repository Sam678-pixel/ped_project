package fonea.ped.usecase.miseEnStage;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.MiseEnStage.Decrochage;
import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.Renouvellement;

/**
 * Port unique de persistance de l'objet métier « mise en stage ».
 *
 * <p>Regroupe la mise en stage, ses décrochages et ses renouvellements.
 * Les méthodes des sous-objets sont suffixées pour lever toute ambiguïté.
 */
public interface MiseEnStageRepository {

    // ==================== MiseEnStage ====================

    MiseEnStage sauvegarder(MiseEnStage miseEnStage);

    Optional<MiseEnStage> trouverParId(String idMiseStage);

    List<MiseEnStage> trouverToutes();

    long compterStagesEnCours();

    List<MiseEnStage> trouverParEntreprise(String idEntreprise);

    List<MiseEnStage> trouverParDiplome(String idDiplome);

    Optional<MiseEnStage> trouverStageActifParDiplome(String idDiplome);

    Optional<MiseEnStage> trouverParSelection(String idSelection);

    boolean existeParSelection(String idSelection);

    boolean existeParId(String id);

    void supprimer(String id);

    String prochainId();

    // ==================== Decrochage ====================

    Decrochage sauvegarder(Decrochage decrochage);

    Optional<Decrochage> trouverDecrochageParId(String idDecrochage);

    List<Decrochage> trouverTousDecrochages();

    long compterDecrochages();

    Optional<Decrochage> trouverDecrochageParMiseEnStage(String idMiseStage);

    boolean existeDecrochageParMiseEnStage(String idMiseStage);

    boolean existeDecrochageParId(String idDecrochage);

    void supprimerDecrochage(String idDecrochage);

    String prochainIdDecrochage();

    // ==================== Renouvellement ====================

    Renouvellement sauvegarder(Renouvellement renouvellement);

    Optional<Renouvellement> trouverRenouvellementParId(String idRenouvellement);

    List<Renouvellement> trouverTousRenouvellements();

    Optional<Renouvellement> trouverRenouvellementParMiseEnStage(String idMiseStage);

    boolean existeRenouvellementParMiseEnStage(String idMiseStage);

    boolean existeRenouvellementParId(String idRenouvellement);

    void supprimerRenouvellement(String idRenouvellement);

    String prochainIdRenouvellement();
}

