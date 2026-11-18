package fonea.ped.useCase.useCaseOffres.ports;

import java.util.List;
import java.util.Optional;

import fonea.ped.domain.Offres.OffreImage;

public interface OffreImageRepository {

    OffreImage sauvegarder(OffreImage image);

    Optional<OffreImage> trouverParId(String idImage);

    List<OffreImage> trouverParOffre(String idOffre);

    int compterParOffre(String idOffre);

    void mettreAJourOrdre(String idImage, int ordre);

    void supprimer(String idImage);

    void supprimerParOffre(String idOffre);

    String prochainId();
}
