package fonea.ped.usecase.preselection;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.PreselectionCritere;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.Preselection;

/**
 * Port unique de persistance de l'objet métier « présélection ».
 *
 * <p>Regroupe la présélection, ses lots et ses critères. Les méthodes des
 * sous-objets sont suffixées pour lever toute ambiguïté.
 */
public interface PreselectionRepository {

    // ==================== Preselection ====================

    Preselection sauvegarder(Preselection preselection);

    Optional<Preselection> trouverParId(String idPreselection);

    List<Preselection> trouverToutes();

    List<Preselection> trouverParCandidature(String idCandidature);

    List<Preselection> trouverParOffre(String idOffre);

    List<Preselection> trouverPerimees(LocalDate date);

    boolean existeParId(String idPreselection);

    boolean existeParCandidature(String idCandidature);

    List<Preselection> trouverParAgent(String idAgent);

    void supprimer(String idPreselection);

    String prochainId();

    // ==================== LotPreselection ====================

    LotPreselection sauvegarder(LotPreselection lot);

    Optional<LotPreselection> trouverLotParId(String idLot);

    List<LotPreselection> trouverTousLots();

    List<LotPreselection> trouverLotsParOffre(String idOffre);

    List<LotPreselection> trouverLotsParAgent(String idAgent);

    Optional<LotPreselection> trouverLotParCandidature(String idCandidature);

    void supprimerLotsParOffre(String idOffre);

    String prochainIdLot();

    // ==================== PreselectionCritere ====================

    PreselectionCritere sauvegarder(PreselectionCritere liaison);

    List<PreselectionCritere> trouverCriteresParPreselection(String idPreselection);

    List<PreselectionCritere> trouverLiaisonsParCritere(String idCritere);

    boolean existeLiaisonCritere(String idPreselection, String idCritere);

    void supprimerLiaisonCritere(String idPreselection, String idCritere);
}

