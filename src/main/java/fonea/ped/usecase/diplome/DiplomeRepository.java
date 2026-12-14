package fonea.ped.usecase.diplome;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.diplome.DiplomeCompetence;

/**
 * Port unique de persistance de l'objet métier « diplôme ».
 *
 * <p>Regroupe le diplômé et ses compétences ({@code possede}).
 */
public interface DiplomeRepository {

    // ==================== Diplome ====================

    Diplome sauvegarder(Diplome diplome);

    Optional<Diplome> trouverParId(String idDiplome);

    List<Diplome> trouverTous();

    boolean existeParId(String idDiplome);

    String prochainId();

    // ==================== DiplomeCompetence ====================

    DiplomeCompetence sauvegarder(DiplomeCompetence liaison);

    List<DiplomeCompetence> trouverParDiplome(String idDiplome);

    List<DiplomeCompetence> trouverParCompetence(String idCompetence);

    boolean existe(String idDiplome, String idCompetence);

    void supprimer(String idDiplome, String idCompetence);
}

