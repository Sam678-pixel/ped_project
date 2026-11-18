package fonea.ped.useCase.useCaseOffres.ports;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import fonea.ped.domain.Offres.OffresStages;

public interface OffreRepository {

    OffresStages sauvegarder(OffresStages offre);

    /**
     * Mise à jour avec contrôle de concurrence optimiste (RG-19/RG-20).
     *
     * @param versionAttendue version lue avant la modification
     * @throws fonea.ped.domain.exceptions.ConflitVersionException si la version stockée diffère
     */
    OffresStages mettreAJour(OffresStages offre, int versionAttendue);

    Optional<OffresStages> trouverParId(String idOffre);

    List<OffresStages> trouverToutes();

    List<OffresStages> trouverParConvention(String idConvention);

    /** Offres à clôturer à la date donnée (RG-18). */
    List<OffresStages> trouverACloturer(LocalDate date);

    boolean existeParId(String idOffre);

    String prochainId();

    List<OffresStages> offrePubliees();

    void supprimer(String idOffre);
}
