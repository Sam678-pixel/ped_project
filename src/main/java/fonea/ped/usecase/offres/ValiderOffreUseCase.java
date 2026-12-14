package fonea.ped.usecase.offres;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.entity.exceptions.ConventionNonActiveException;
import fonea.ped.entity.exceptions.DateInvalideException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

/**
 * Validation/publication d'une offre par le Directeur de la Publication.
 *
 * <p>En_attente â†’ Publiee et Suspendue â†’ Publiee (RG-15/RG-16). La convention
 * doit Ãªtre active, la date de clÃ´ture future et la version inchangÃ©e depuis
 * la lecture (RG-19). La premiÃ¨re publication notifie tous les diplÃ´mÃ©s
 * (RG-22) ; les republications ne renvoient pas de notification.</p>
 */
@Service
@Transactional
public class ValiderOffreUseCase {

    private final OffreRepository offreRepository;
    private final PublicationRepository publicationRepository;
    private final ConventionRepository conventionRepository;
    private final NotificationsRecrutement notifications;

    public ValiderOffreUseCase(OffreRepository offreRepository,
                               PublicationRepository publicationRepository,
                               ConventionRepository conventionRepository,
                               NotificationsRecrutement notifications) {
        this.offreRepository = offreRepository;
        this.publicationRepository = publicationRepository;
        this.conventionRepository = conventionRepository;
        this.notifications = notifications;
    }

    public ValiderOffreResponse executer(ValiderOffreRequest request) {
        OffresStages offre = OffreSupport.charger(offreRepository, request.getIdOffre());
        OffreSupport.exigerVersion(offre, request.getVersion());
        int versionLue = offre.getVersion();

        Convention convention = conventionRepository.trouverParId(offre.getIdConvention())
                .orElseThrow(() -> new ConventionIntrouvableException(offre.getIdConvention()));
        if (convention.getStatutConvention() != StatutConvention.ACTIVE) {
            throw new ConventionNonActiveException(
                    convention.getIdConvention(), convention.getStatutConvention().name());
        }

        if (request.getDateCloture() != null
                && !request.getDateCloture().equals(offre.getDateCloture())) {
            offre.replanifierDateCloture(request.getDateCloture(), request.getIdValidateur());
        }
        if (offre.getDateCloture() == null
                || !offre.getDateCloture().isAfter(LocalDate.now())) {
            throw new DateInvalideException(
                    "La date de clÃ´ture de l'offre doit Ãªtre postÃ©rieure Ã  aujourd'hui.");
        }

        boolean premierePublication = offre.publier(request.getIdValidateur());
        offreRepository.mettreAJour(offre, versionLue);

        Publication publication = enregistrerTracePublication(offre, request.getIdAgent());

        if (premierePublication) {
            notifications.notifierTousLesDiplomes(
                    NotificationsRecrutement.OFFRE_PUBLIEE,
                    "Nouvelle offre de stage publiÃ©e : " + offre.getIntitule());
        }

        return new ValiderOffreResponse(
                publication.getIdPublication(),
                offre.getIdOffre(),
                publication.getDatePublication(),
                offre.getDateCloture(),
                offre.getStatutOffre(),
                premierePublication);
    }

    private Publication enregistrerTracePublication(OffresStages offre, String idAgent) {
        List<Publication> existantes = publicationRepository.trouverParOffre(offre.getIdOffre());
        Publication publication;
        if (existantes.isEmpty()) {
            publication = new Publication(
                    publicationRepository.prochainId(),
                    LocalDate.now(),
                    offre.getDateCloture(),
                    idAgent,
                    offre.getIdOffre());
        } else {
            publication = existantes.get(0);
            publication.replanifier(offre.getDateCloture());
        }
        publicationRepository.sauvegarder(publication);
        return publication;
    }
}



