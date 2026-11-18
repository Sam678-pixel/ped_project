package fonea.ped.useCase.useCaseRecrutement.ports;

import java.util.List;
import java.util.Optional;

import fonea.ped.domain.recrutement.Entretien;

/**
 * Port de persistance des entretiens planifiés par l'entreprise (RG-40).
 */
public interface EntretienRepository {

    Entretien sauvegarder(Entretien entretien);

    Optional<Entretien> trouverParId(String idEntretien);

    List<Entretien> trouverParSelection(String idSelection);

    List<Entretien> trouverTous();

    String prochainId();
}
