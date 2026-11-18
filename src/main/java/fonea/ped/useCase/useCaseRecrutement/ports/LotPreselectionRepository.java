package fonea.ped.useCase.useCaseRecrutement.ports;

import java.util.List;
import java.util.Optional;

import fonea.ped.domain.recrutement.LotPreselection;

/**
 * Port de persistance des lots de présélection (RG-31 à RG-34).
 * Les candidatures d'un lot sont portées par la table {@code ligne_lot}.
 */
public interface LotPreselectionRepository {

    LotPreselection sauvegarder(LotPreselection lot);

    Optional<LotPreselection> trouverParId(String idLot);

    List<LotPreselection> trouverToutes();

    List<LotPreselection> trouverParOffre(String idOffre);

    List<LotPreselection> trouverParAgent(String idAgent);

    /** Lot auquel appartient une candidature, s'il existe. */
    Optional<LotPreselection> trouverParCandidature(String idCandidature);

    void supprimerParOffre(String idOffre);

    String prochainId();
}
