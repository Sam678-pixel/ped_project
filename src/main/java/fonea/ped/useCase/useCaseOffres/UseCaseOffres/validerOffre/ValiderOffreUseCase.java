package fonea.ped.useCase.useCaseOffres.UseCaseOffres.validerOffre;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.convention.model.Convention;
import fonea.ped.domain.convention.model.StatutConvention;
import fonea.ped.domain.exceptions.ConventionIntrouvableException;
import fonea.ped.domain.exceptions.ConventionNonActiveException;
import fonea.ped.domain.exceptions.DateInvalideException;
import fonea.ped.useCase.UseCaseConvention.ports.ConventionRepository;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

/**
 * Validation/publication d'une offre par le Directeur de la Publication.
 *
 * <p>En_attente → Publiee et Suspendue → Publiee (RG-15/RG-16). La convention
 * doit être active, la date de clôture future et la version inchangée depuis
 * la lecture (RG-19). La première publication notifie tous les diplômés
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
                    "La date de clôture de l'offre doit être postérieure à aujourd'hui.");
        }

        boolean premierePublication = offre.publier(request.getIdValidateur());
        offreRepository.mettreAJour(offre, versionLue);

        Publication publication = enregistrerTracePublication(offre, request.getIdAgent());

        if (premierePublication) {
            notifications.notifierTousLesDiplomes(
                    NotificationsRecrutement.OFFRE_PUBLIEE,
                    "Nouvelle offre de stage publiée : " + offre.getIntitule());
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
