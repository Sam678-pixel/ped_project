package fonea.ped.usecase.convention;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.ResiliationMotif;

/**
 * Port unique de persistance de l'objet métier « convention ».
 *
 * <p>Regroupe la convention, ses résiliations et les motifs associés à chaque
 * résiliation. Les méthodes des sous-objets sont suffixées pour lever toute
 * ambiguïté.
 */
public interface ConventionRepository {

    // ==================== Convention ====================

    Convention sauvegarder(Convention convention);

    Optional<Convention> trouverParId(String idConvention);

    List<Convention> trouverToutes();

    List<Convention> trouverParEntreprise(String idEntreprise);

    List<Convention> trouverActives();

    boolean existeParId(String idConvention);

    void supprimer(String idConvention);

    String prochainId();

    // ==================== Resiliation ====================

    Resiliation sauvegarder(Resiliation resiliation);

    Optional<Resiliation> trouverResiliationParId(String idResiliation);

    List<Resiliation> trouverResiliationsParConvention(String idConvention);

    List<Resiliation> trouverToutesResiliations();

    boolean existeResiliationParId(String idResiliation);

    void supprimerResiliation(String idResiliation);

    String prochainIdResiliation();

    // ==================== ResiliationMotif ====================

    ResiliationMotif sauvegarder(ResiliationMotif liaison);

    List<ResiliationMotif> trouverMotifsParResiliation(String idResiliation);

    List<ResiliationMotif> trouverResiliationsParMotif(String idMotifResiliation);

    boolean existeResiliationMotif(String idResiliation, String idMotifResiliation);

    void supprimerResiliationMotif(String idResiliation, String idMotifResiliation);
}

