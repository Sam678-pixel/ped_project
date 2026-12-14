package fonea.ped.usecase.offres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffreCompetence;
import fonea.ped.entity.Offres.OffreCritere;
import fonea.ped.entity.Offres.OffrePrerequis;
import fonea.ped.entity.Offres.OffreQualification;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.entity.exceptions.ConventionNonActiveException;
import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.parametres.PosteRepository;
import fonea.ped.usecase.StockageOffres;
import fonea.ped.usecase.candidature.CandidatureRepository;

/**
 * Correction d'une offre (RG-13) avec contrÃ´le de version (RG-20).
 * AutorisÃ©e en Brouillon, En_attente et Suspendue uniquement.
 */
@Service
@Transactional
public class ModifierOffreUseCase {

    private final OffreRepository offreRepository;
    private final ConventionRepository conventionRepository;
    private final DomaineRepository domaineRepository;
    private final PosteRepository posteRepository;
    private final StockageOffres stockageOffres;
    private final CandidatureRepository candidatureRepository;

    public ModifierOffreUseCase(OffreRepository offreRepository,
                                ConventionRepository conventionRepository,
                                DomaineRepository domaineRepository,
                                PosteRepository posteRepository,
                                StockageOffres stockageOffres,
                                CandidatureRepository candidatureRepository) {
        this.offreRepository = offreRepository;
        this.conventionRepository = conventionRepository;
        this.domaineRepository = domaineRepository;
        this.posteRepository = posteRepository;
        this.stockageOffres = stockageOffres;
        this.candidatureRepository = candidatureRepository;
    }

    public OffresStages executer(ModifierOffreRequest request, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, request.getIdOffre());
        OffreSupport.exigerVersion(offre, request.getVersion());
        offre.exigerModifiable();

        if (request.getIdConvention() == null || request.getIdConvention().isBlank()) {
            throw new IllegalArgumentException("La convention est obligatoire.");
        }
        if (request.getIdDomaine() == null || request.getIdDomaine().isBlank()) {
            throw new IllegalArgumentException("Le domaine est obligatoire.");
        }
        if (request.getIdPoste() == null || request.getIdPoste().isBlank()) {
            throw new IllegalArgumentException("Le poste est obligatoire.");
        }

        Convention convention = conventionRepository.trouverParId(request.getIdConvention())
                .orElseThrow(() -> new ConventionIntrouvableException(request.getIdConvention()));
        if (convention.getStatutConvention() != StatutConvention.ACTIVE) {
            throw new ConventionNonActiveException(
                    convention.getIdConvention(), convention.getStatutConvention().name());
        }
        if (!domaineRepository.existeParId(request.getIdDomaine())) {
            throw new ReferenceIntrouvableException("Domaine", request.getIdDomaine());
        }
        if (!posteRepository.existeParId(request.getIdPoste())) {
            throw new ReferenceIntrouvableException("Poste", request.getIdPoste());
        }

        int versionAttendue = offre.getVersion();
        String ancienIntitule = offre.getIntitule();
        offre.modifier(
                request.getIntitule(),
                request.getDescription(),
                request.getVilleStage(),
                request.getDuree(),
                request.getNbrePlaces(),
                request.getIdPoste(),
                request.getIdDomaine(),
                request.getIdConvention(),
                request.getDateCloture(),
                idActeur);

        offreRepository.mettreAJour(offre, versionAttendue);
        remplacerLiaisons(offre.getIdOffre(), request);

        // Le rÃ©pertoire de l'offre suit son intitulÃ© (RG-60) ; les chemins
        // des documents dÃ©jÃ  dÃ©posÃ©s sont mis Ã  jour en consÃ©quence.
        String nouvelIntitule = offre.getIntitule();
        if (ancienIntitule != null && nouvelIntitule != null
                && !ancienIntitule.equals(nouvelIntitule)) {
            String ancienChemin = stockageOffres.cheminRepertoireOffre(
                    ancienIntitule, offre.getIdOffre());
            boolean repertoirExistait = stockageOffres.existe(ancienChemin);
            String nouveauChemin = stockageOffres.renommerRepertoireOffre(
                    ancienIntitule, nouvelIntitule, offre.getIdOffre());
            if (repertoirExistait) {
                candidatureRepository.remplacerPrefixeChemin(ancienChemin, nouveauChemin);
            }
        }
        return offre;
    }

    private void remplacerLiaisons(String idOffre, ModifierOffreRequest request) {
        if (request.getIdsCompetences() != null) {
            offreRepository.supprimerCompetencesParOffre(idOffre);
            for (String id : request.getIdsCompetences()) {
                offreRepository.sauvegarder(
                        new OffreCompetence(offreRepository.prochainIdCompetence(), idOffre, id));
            }
        }
        if (request.getIdsCriteres() != null) {
            offreRepository.supprimerCriteresParOffre(idOffre);
            for (String id : request.getIdsCriteres()) {
                offreRepository.sauvegarder(
                        new OffreCritere(offreRepository.prochainIdCritere(), idOffre, id));
            }
        }
        if (request.getIdsPrerequis() != null) {
            offreRepository.supprimerPrerequisParOffre(idOffre);
            for (String id : request.getIdsPrerequis()) {
                offreRepository.sauvegarder(
                        new OffrePrerequis(offreRepository.prochainIdPrerequis(), idOffre, id));
            }
        }
        if (request.getIdsQualifications() != null) {
            offreRepository.supprimerQualificationsParOffre(idOffre);
            for (String id : request.getIdsQualifications()) {
                offreRepository.sauvegarder(
                        new OffreQualification(offreRepository.prochainIdQualification(), idOffre, id));
            }
        }
    }
}





