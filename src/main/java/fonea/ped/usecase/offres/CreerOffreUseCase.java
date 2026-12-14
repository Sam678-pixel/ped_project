package fonea.ped.usecase.offres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import fonea.ped.entity.Offres.*;

import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationRepository;
import fonea.ped.usecase.notification.NotificationsUtilisateur;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.notification.DiffusionNotifications;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.parametres.CompetenceRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.parametres.MetierRepository;
import fonea.ped.usecase.parametres.PosteRepository;
import fonea.ped.usecase.parametres.PrerequisRepository;
import fonea.ped.usecase.parametres.QualificationRepository;
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.*;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;

import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.entity.exceptions.ConventionNonActiveException;
import fonea.ped.entity.exceptions.DateInvalideException;
import fonea.ped.entity.exceptions.OffreIncompleteException;
import fonea.ped.entity.exceptions.ReferenceIntrouvableException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Création d'une offre (RG-11).
 *
 * <p>Seuls les champs de base sont obligatoires : intitulé, description, ville,
 * durée, domaine, poste, convention et date de clôture. Les compétences,
 * critères, prérequis et qualifications sont facultatifs. Le nombre de places
 * est indicatif : aucune contrainte de capacité n'est appliquée.</p>
 *
 * <p>L'entreprise n'est jamais fournie par le client : elle est déduite de la
 * convention rattachée. Le créateur est l'agent FONEA authentifié.</p>
 */
@Service
@Transactional
public class CreerOffreUseCase {
    private final OffreRepository offreRepository;
    private final ConventionRepository conventionRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final DomaineRepository domaineRepository;
    private final PosteRepository posteRepository;
    private final MetierRepository metierRepository;
    private final SecteurRepository secteurRepository;
    private final QualificationRepository qualificationRepository;
    private final CompetenceRepository competenceRepository;
    private final PrerequisRepository prerequisRepository;
    private final CritereRepository critereRepository;

    private final StockageOffres stockageOffres;

    public CreerOffreUseCase(OffreRepository offreRepository,
                             ConventionRepository conventionRepository,
                             EntrepriseRepository entrepriseRepository,
                             DomaineRepository domaineRepository,
                             PosteRepository posteRepository,
                             MetierRepository metierRepository,
                             SecteurRepository secteurRepository,
                             QualificationRepository qualificationRepository,
                             CompetenceRepository competenceRepository,
                             PrerequisRepository prerequisRepository,
                             CritereRepository critereRepository,
                             StockageOffres stockageOffres) {
        this.offreRepository = offreRepository;
        this.conventionRepository = conventionRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.domaineRepository = domaineRepository;
        this.posteRepository = posteRepository;
        this.metierRepository = metierRepository;
        this.secteurRepository = secteurRepository;
        this.qualificationRepository = qualificationRepository;
        this.competenceRepository = competenceRepository;
        this.prerequisRepository = prerequisRepository;
        this.critereRepository = critereRepository;
        this.stockageOffres = stockageOffres;
    }

    public CreerOffreResponse executer(CreerOffreRequest request) {
        return executer(request, null);
    }

    public CreerOffreResponse executer(CreerOffreRequest request, String idCreateur) {

        // 1. Champs de base obligatoires (RG-11)
        if (request.getIntitule() == null || request.getIntitule().isBlank()) {
            throw new IllegalArgumentException("L'intitulé de l'offre est obligatoire.");
        }
        if (request.getDescription() == null || request.getDescription().isBlank()) {
            throw new IllegalArgumentException("La description de l'offre est obligatoire.");
        }
        if (request.getVilleStage() == null || request.getVilleStage().isBlank()) {
            throw new IllegalArgumentException("La ville du stage est obligatoire.");
        }
        if (request.getDuree() == null || request.getDuree() <= 0) {
            throw new IllegalArgumentException("La durée du stage doit être strictement positive.");
        }
        if (request.getDateCloture() == null
                || !request.getDateCloture().isAfter(LocalDate.now())) {
            throw new DateInvalideException(
                    "La date de clôture de l'offre doit être postérieure à aujourd'hui.");
        }
        if (request.getIdConvention() == null || request.getIdConvention().isBlank()) {
            throw new OffreIncompleteException(null, "idConvention");
        }
        if (request.getIdDomaine() == null || request.getIdDomaine().isBlank()) {
            throw new OffreIncompleteException(null, "idDomaine");
        }
        if (request.getIdPoste() == null || request.getIdPoste().isBlank()) {
            throw new OffreIncompleteException(null, "idPoste");
        }

        // 2. Vérifier la convention et en déduire l'entreprise
        Convention convention = conventionRepository.trouverParId(request.getIdConvention())
                .orElseThrow(() -> new ConventionIntrouvableException(request.getIdConvention()));

        if (convention.getStatutConvention() != StatutConvention.ACTIVE) {
            throw new ConventionNonActiveException(
                    convention.getIdConvention(),
                    convention.getStatutConvention().name()
            );
        }

        String idEntreprise = convention.getIdEntreprise();
        if (request.getIdEntreprise() != null
                && !request.getIdEntreprise().equals(idEntreprise)) {
            throw new IllegalArgumentException(
                    "La convention " + convention.getIdConvention()
                            + " n'appartient pas à l'entreprise " + request.getIdEntreprise() + ".");
        }

        // 3. Vérifier les références obligatoires
        if (idEntreprise == null || !entrepriseRepository.existeParId(idEntreprise)) {
            throw new ReferenceIntrouvableException("Entreprise", idEntreprise);
        }
        if (!domaineRepository.existeParId(request.getIdDomaine())) {
            throw new ReferenceIntrouvableException("Domaine", request.getIdDomaine());
        }
        if (!posteRepository.existeParId(request.getIdPoste())) {
            throw new ReferenceIntrouvableException("Poste", request.getIdPoste());
        }

        // 4. Les listes sont facultatives ; si fournies, chaque référence doit exister.
        verifierExistenceListe(request.getIdsCompetences(), competenceRepository::existeParId, "Compétence");
        verifierExistenceListe(request.getIdsCriteres(), critereRepository::existeParId, "Critère");
        verifierExistenceListe(request.getIdsPrerequis(), prerequisRepository::existeParId, "Prérequis");
        verifierExistenceListe(request.getIdsQualifications(), qualificationRepository::existeParId, "Qualification");

        // 5. Création de l'offre (Brouillon, version 0)
        String nouvelId = offreRepository.prochainId();
        LocalDateTime maintenant = LocalDateTime.now();
        OffresStages offre = new OffresStages(
                nouvelId,
                request.getIntitule(),
                request.getDescription(),
                request.getVilleStage(),
                request.getDuree(),
                StatutOffre.BROUILLON,
                request.getNbrePlaces(),
                request.getIdPoste(),
                request.getIdDomaine(),
                request.getIdConvention(),
                request.getDateCloture(),
                0,
                idCreateur,
                idCreateur,
                null,
                maintenant,
                null,
                null,
                null,
                false
        );
        offreRepository.sauvegarder(offre);

        // 6. Création des liaisons
        enregistrerLiaisons(offre.getIdOffre(), request);

        // 7. Répertoire de l'offre (RG-59) : un échec annule la création.
        stockageOffres.creerRepertoireOffre(offre.getIntitule(), offre.getIdOffre());

        // 8. Réponse
        return new CreerOffreResponse(
                offre.getIdOffre(),
                offre.getIntitule(),
                offre.getVilleStage(),
                offre.getDureeMois(),
                offre.getNbrePlaces(),
                offre.getStatutOffre(),
                offre.getIdConvention(),
                offre.getIdDomaine(),
                offre.getIdPoste(),
                request.getIdMetier(),
                request.getIdSecteur(),
                idEntreprise,
                request.getIdsCompetences(),
                request.getIdsCriteres(),
                request.getIdsPrerequis(),
                request.getIdsQualifications(),
                offre.getDateCloture(),
                offre.getVersion()
        );
    }

    private void enregistrerLiaisons(String idOffre, CreerOffreRequest request) {
        if (request.getIdsCompetences() != null) {
            for (String id : request.getIdsCompetences()) {
                offreRepository.sauvegarder(
                        new OffreCompetence(offreRepository.prochainIdCompetence(), idOffre, id));
            }
        }
        if (request.getIdsCriteres() != null) {
            for (String id : request.getIdsCriteres()) {
                offreRepository.sauvegarder(
                        new OffreCritere(offreRepository.prochainIdCritere(), idOffre, id));
            }
        }
        if (request.getIdsPrerequis() != null) {
            for (String id : request.getIdsPrerequis()) {
                offreRepository.sauvegarder(
                        new OffrePrerequis(offreRepository.prochainIdPrerequis(), idOffre, id));
            }
        }
        if (request.getIdsQualifications() != null) {
            for (String id : request.getIdsQualifications()) {
                offreRepository.sauvegarder(
                        new OffreQualification(offreRepository.prochainIdQualification(), idOffre, id));
            }
        }
    }

    private void verifierExistenceListe(List<String> ids,
                                        java.util.function.Predicate<String> existeFn,
                                        String type) {
        if (ids == null) {
            return;
        }
        for (String id : ids) {
            if (id == null || !existeFn.test(id)) {
                throw new ReferenceIntrouvableException(type, id);
            }
        }
    }
}








