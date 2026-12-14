package fonea.ped.usecase.entreprise;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.entreprise.Entreprise;
import fonea.ped.entity.entreprise.EntrepriseSecteur;

/**
 * Port unique de persistance de l'objet métier « entreprise ».
 *
 * <p>Regroupe l'entreprise et ses secteurs d'activité ({@code appartient_a}).
 */
public interface EntrepriseRepository {

    // ==================== Entreprise ====================

    Entreprise sauvegarder(Entreprise entreprise);

    Optional<Entreprise> trouverParId(String idEntreprise);

    List<Entreprise> trouverToutes();

    boolean existeParId(String idEntreprise);

    String prochainId();

    // ==================== EntrepriseSecteur ====================

    EntrepriseSecteur sauvegarder(EntrepriseSecteur liaison);

    List<EntrepriseSecteur> trouverParEntreprise(String idEntreprise);

    List<EntrepriseSecteur> trouverParSecteur(String idSecteur);

    boolean existe(String idEntreprise, String idSecteur);

    void supprimer(String idEntreprise, String idSecteur);
}

