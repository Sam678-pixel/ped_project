package fonea.ped.usecase.insertion;

import java.time.LocalDate;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

import fonea.ped.usecase.parametres.PosteRepository;
import fonea.ped.entity.exceptions.*;
import fonea.ped.entity.insertion.Contrat;
import fonea.ped.entity.insertion.Insertion;
import fonea.ped.entity.insertion.StatutContrat;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.parametres.TypeContratRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'usage Â« insÃ©rer Â» : l'entreprise propose un contrat de travail au
 * diplÃ´mÃ© Ã  la fin du stage (RG-50, RG-51).
 *
 * <p>L'insertion rÃ©sulte d'une mise en stage {@code TERMINEE} et ne porte
 * qu'un seul contrat. Le contrat naÃ®t {@code EN_ATTENTE} : c'est le diplÃ´mÃ©
 * qui l'accepte ou le refuse (RG-52).</p>
 */
@Service
@Transactional
public class InsererUseCase {

    private final MiseEnStageRepository miseEnStageRepository;
    private final InsertionRepository insertionRepository;
    private final ContratRepository contratRepository;
    private final TypeContratRepository typeContratRepository;
    private final PosteRepository posteRepository;
    private final NotificationsRecrutement notifications;

    public InsererUseCase(MiseEnStageRepository miseEnStageRepository,
                          InsertionRepository insertionRepository,
                          ContratRepository contratRepository,
                          TypeContratRepository typeContratRepository,
                          PosteRepository posteRepository,
                          NotificationsRecrutement notifications) {
        this.miseEnStageRepository = miseEnStageRepository;
        this.insertionRepository = insertionRepository;
        this.contratRepository = contratRepository;
        this.typeContratRepository = typeContratRepository;
        this.posteRepository = posteRepository;
        this.notifications = notifications;
    }

    public InsererResponse executer(InsererRequest request) {

        // 1. VÃ©rifier l'existence de la mise en stage.
        MiseEnStage miseEnStage = miseEnStageRepository.trouverParId(request.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(request.getIdMiseStage()));

        // 2. L'insertion rÃ©sulte d'une mise en stage terminÃ©e (RG-50).
        if (miseEnStage.getStatutStage() != StatutStage.TERMINEE) {
            throw new InsertionImpossibleException(
                    miseEnStage.getIdMiseStage(),
                    miseEnStage.getStatutStage().name());
        }

        // 3. Une seule insertion â€” donc un seul contrat â€” par mise en stage.
        if (insertionRepository.existeParMiseEnStage(miseEnStage.getIdMiseStage())) {
            throw new InsertionDejaExistanteException(miseEnStage.getIdMiseStage());
        }

        // 4. VÃ©rifier le poste.
        if (!posteRepository.existeParId(request.getIdPoste())) {
            throw new PosteIntrouvableException(request.getIdPoste());
        }

        // 5. VÃ©rifier le type de contrat.
        if (!typeContratRepository.existeParId(request.getIdTypeContrat())) {
            throw new TypeContratIntrouvableException(request.getIdTypeContrat());
        }

        // 6. VÃ©rifier la date d'embauche.
        if (request.getDateEmbauche() == null) {
            throw new DateEmbaucheInvalideException("La date d'embauche est obligatoire.");
        }

        // 7. VÃ©rifier le salaire.
        if (request.getSalaire() == null || request.getSalaire() <= 0) {
            throw new SalaireInvalideException("Le salaire doit Ãªtre strictement positif.");
        }

        // 8. VÃ©rifier les dates du contrat.
        if (request.getDateDebutContrat() == null) {
            throw new DatesContratInvalidesException("La date de dÃ©but du contrat est obligatoire.");
        }
        if (request.getDateFinContrat() != null
                && request.getDateFinContrat().isBefore(request.getDateDebutContrat())) {
            throw new DatesContratInvalidesException(
                    "La date de fin du contrat doit Ãªtre postÃ©rieure ou Ã©gale Ã  la date de dÃ©but.");
        }

        // 9. CrÃ©ation de l'insertion.
        String idInsertion = insertionRepository.prochainId();
        Insertion insertion = new Insertion(
                idInsertion,
                request.getDateEmbauche(),
                request.getIdPoste(),
                miseEnStage.getIdMiseStage()
        );
        insertionRepository.sauvegarder(insertion);

        // 10. CrÃ©ation du contrat associÃ©, en attente de la rÃ©ponse du diplÃ´mÃ©.
        String idContrat = contratRepository.prochainId();
        Contrat contrat = new Contrat(
                idContrat,
                request.getDateDebutContrat(),
                request.getDateFinContrat(),
                request.getSalaire(),
                request.getIdTypeContrat(),
                insertion.getIdInsertion(),
                StatutContrat.EN_ATTENTE
        );
        contratRepository.sauvegarder(contrat);

        // 11. Tant que le diplÃ´mÃ© n'a pas acceptÃ©, le stage reste sans insertion.
        miseEnStage.marquerSansInsertion(true);
        miseEnStageRepository.sauvegarder(miseEnStage);

        // 12. Le diplÃ´mÃ© est informÃ© du contrat qui lui est proposÃ©.
        notifications.notifierCandidatDeSelection(
                miseEnStage.getIdSelection(),
                NotificationsRecrutement.CONTRAT_PROPOSE,
                "Un contrat de travail vous est proposÃ© Ã  l'issue de votre stage.");

        return new InsererResponse(
                insertion.getIdInsertion(),
                insertion.getDateEmbauche(),
                insertion.getIdPoste(),
                contrat.getIdTypeContrat(),
                insertion.getIdMiseStage(),
                contrat.getIdContrat(),
                contrat.getDateDebut(),
                contrat.getDateFin(),
                contrat.getSalaire(),
                contrat.getStatut()
        );
    }
}




