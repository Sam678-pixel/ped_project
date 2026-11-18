package fonea.ped.useCase.useCaseOffres.ports;

import java.util.List;

import fonea.ped.domain.Offres.OffreCritere;

public interface OffreCritereRepository {
	OffreCritere sauvegarder(OffreCritere liaison);
    List<OffreCritere> trouverParOffre(String idOffre);
    List<OffreCritere> trouverParCritere(String id);
    void supprimerParOffre(String idOffre);
    String prochainId();
}
