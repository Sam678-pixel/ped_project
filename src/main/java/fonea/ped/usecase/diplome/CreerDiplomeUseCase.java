package fonea.ped.usecase.diplome;



import java.time.LocalDate;



import fonea.ped.entity.diplome.Diplome;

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
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;

import fonea.ped.entity.exceptions.DateInvalideException;



import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



@Service

@Transactional

public class CreerDiplomeUseCase {

	

	private final DiplomeRepository diplomeRepository;



    public CreerDiplomeUseCase(DiplomeRepository diplomeRepository) {

        this.diplomeRepository = diplomeRepository;

    }



    public CreerDiplomeResponse executer(CreerDiplomeRequest request) {



        if (request.getNom() == null || request.getNom().isBlank()) {

            throw new IllegalArgumentException("Le nom est obligatoire.");

        }

        if (request.getPrenom() == null || request.getPrenom().isBlank()) {

            throw new IllegalArgumentException("Le prénom est obligatoire.");

        }

        if (request.getDateNaissance() == null) {

            throw new DateInvalideException("La date de naissance est obligatoire.");

        }

        if (request.getDateNaissance().isAfter(LocalDate.now())) {

            throw new DateInvalideException("La date de naissance ne peut pas être dans le futur.");

        }



        String nouvelId = diplomeRepository.prochainId();

        Diplome diplome = new Diplome(

                nouvelId,

                request.getNom(),

                request.getPrenom(),

                request.getDateNaissance(),

                request.getsexe(),

                request.getniveauDiplome(),

                request.getanneObtention(),

                request.getfiliere(),

                request.idUtilisateur()

        );

        

        /*

         * public Diplome(String idDiplome, String nom, String prenom,

                   LocalDate dateNaissance, String sexe, String niveauDiplome,

                   String anneeObtention, String filiere, String idUtilisateur) {

        

         */

        diplomeRepository.sauvegarder(diplome);



        return new CreerDiplomeResponse(

                diplome.getIdDiplome(),

                diplome.getNom(),

                diplome.getPrenom(),

                diplome.getDateNaissance(),

                diplome.calculerAge()

        );

    }

}







