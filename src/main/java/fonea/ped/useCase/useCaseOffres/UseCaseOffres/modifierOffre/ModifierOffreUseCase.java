package fonea.ped.useCase.useCaseOffres.UseCaseOffres.modifierOffre;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffreCompetence;
import fonea.ped.domain.Offres.OffreCritere;
import fonea.ped.domain.Offres.OffrePrerequis;
import fonea.ped.domain.Offres.OffreQualification;
import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.convention.model.Convention;
import fonea.ped.domain.convention.model.StatutConvention;
import fonea.ped.domain.exceptions.ConventionIntrouvableException;
import fonea.ped.domain.exceptions.ConventionNonActiveException;
import fonea.ped.domain.exceptions.ReferenceIntrouvableException;
import fonea.ped.useCase.UseCaseConvention.ports.ConventionRepository;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.DomaineRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreCompetenceRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreCritereRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffrePrerequisRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreQualificationRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PosteRepository;

/**
 * Correction d'une offre (RG-13) avec contrôle de version (RG-20).
 * Autorisée en Brouillon, En_attente et Suspendue uniquement.
 */
@Service
@Transactional
public class ModifierOffreUseCase {

    private final OffreRepository offreRepository;
    private final ConventionRepository conventionRepository;
    private final DomaineRepository domaineRepository;
    private final PosteRepository posteRepository;
    private final OffreCompetenceRepository offreCompetenceRepository;
    private final OffreCritereRepository offreCritereRepository;
    private final OffrePrerequisRepository offrePrerequisRepository;
    private final OffreQualificationRepository offreQualificationRepository;

    public ModifierOffreUseCase(OffreRepository offreRepository,
                                ConventionRepository conventionRepository,
                                DomaineRepository domaineRepository,
                                PosteRepository posteRepository,
                                OffreCompetenceRepository offreCompetenceRepository,
                                OffreCritereRepository offreCritereRepository,
                                OffrePrerequisRepository offrePrerequisRepository,
                                OffreQualificationRepository offreQualificationRepository) {
        this.offreRepository = offreRepository;
        this.conventionRepository = conventionRepository;
        this.domaineRepository = domaineRepository;
        this.posteRepository = posteRepository;
        this.offreCompetenceRepository = offreCompetenceRepository;
        this.offreCritereRepository = offreCritereRepository;
        this.offrePrerequisRepository = offrePrerequisRepository;
        this.offreQualificationRepository = offreQualificationRepository;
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
        return offre;
    }

    private void remplacerLiaisons(String idOffre, ModifierOffreRequest request) {
        if (request.getIdsCompetences() != null) {
            offreCompetenceRepository.supprimerParOffre(idOffre);
            for (String id : request.getIdsCompetences()) {
                offreCompetenceRepository.sauvegarder(
                        new OffreCompetence(offreCompetenceRepository.prochainId(), idOffre, id));
            }
        }
        if (request.getIdsCriteres() != null) {
            offreCritereRepository.supprimerParOffre(idOffre);
            for (String id : request.getIdsCriteres()) {
                offreCritereRepository.sauvegarder(
                        new OffreCritere(offreCritereRepository.prochainId(), idOffre, id));
            }
        }
        if (request.getIdsPrerequis() != null) {
            offrePrerequisRepository.supprimerParOffre(idOffre);
            for (String id : request.getIdsPrerequis()) {
                offrePrerequisRepository.sauvegarder(
                        new OffrePrerequis(offrePrerequisRepository.prochainId(), idOffre, id));
            }
        }
        if (request.getIdsQualifications() != null) {
            offreQualificationRepository.supprimerParOffre(idOffre);
            for (String id : request.getIdsQualifications()) {
                offreQualificationRepository.sauvegarder(
                        new OffreQualification(offreQualificationRepository.prochainId(), idOffre, id));
            }
        }
    }
}
