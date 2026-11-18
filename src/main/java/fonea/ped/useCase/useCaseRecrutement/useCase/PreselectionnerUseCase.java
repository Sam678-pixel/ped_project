package fonea.ped.useCase.useCaseRecrutement.useCase;

import java.time.LocalDate;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.CandidatureHorsLotException;
import fonea.ped.domain.exceptions.CandidatureIncompleteException;
import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.exceptions.CandidatureNonPreselectionnableException;
import fonea.ped.domain.exceptions.LotPreselectionDejaValideException;
import fonea.ped.domain.exceptions.OffreNonClotureeException;
import fonea.ped.domain.exceptions.PreselectionDejaExistanteException;

import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.domain.recrutement.Preselection;

import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.ServiceClotureOffres;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Présélection d'une candidature par l'agent en charge de son lot (RG-30,
 * RG-31, RG-33).
 *
 * <p>La présélection ne commence qu'après la clôture de l'offre (RG-30) et la
 * candidature doit appartenir à un lot affecté à l'agent appelant.</p>
 */
@Service
@Transactional
public class PreselectionnerUseCase {

    private final CandidatureRepository candidatureRepository;
    private final PreselectionRepository preselectionRepository;
    private final LotPreselectionRepository lotPreselectionRepository;
    private final PublicationRepository publicationRepository;
    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;

    public PreselectionnerUseCase(CandidatureRepository candidatureRepository,
                                  PreselectionRepository preselectionRepository,
                                  LotPreselectionRepository lotPreselectionRepository,
                                  PublicationRepository publicationRepository,
                                  OffreRepository offreRepository,
                                  ServiceClotureOffres serviceClotureOffres) {
        this.candidatureRepository = candidatureRepository;
        this.preselectionRepository = preselectionRepository;
        this.lotPreselectionRepository = lotPreselectionRepository;
        this.publicationRepository = publicationRepository;
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
    }

    public PreselectionnerResponse executer(PreselectionnerRequest request) {

        // 1. Vérifier l'existence de la candidature
        Candidature candidature = candidatureRepository.trouverParId(request.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(request.getIdCandidature()));

        // 2. Vérifier que la candidature est complète
        if (!candidature.sontDocumentsComplets()) {
            throw new CandidatureIncompleteException(candidature.getIdCandidature());
        }

        // 3. Vérifier le statut de la candidature
        StatutCandidature statut = candidature.getStatutCandidature();
        if (statut != StatutCandidature.EN_ATTENTE) {
            throw new CandidatureNonPreselectionnableException(
                    candidature.getIdCandidature(), statut.name());
        }

        // 4. RG-30 : l'offre doit être clôturée (clôture paresseuse comprise)
        OffresStages offre = offreDeLaCandidature(candidature);
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(offre.getIdOffre());
        }

        // 5. RG-31/RG-33 : la candidature doit appartenir à un lot de l'agent
        LotPreselection lot = lotPreselectionRepository
                .trouverParCandidature(candidature.getIdCandidature())
                .orElseThrow(() -> new CandidatureHorsLotException(
                        candidature.getIdCandidature()));
        if (!lot.getIdAgent().equals(request.getIdAgent())) {
            throw new CandidatureHorsLotException(
                    candidature.getIdCandidature(), request.getIdAgent());
        }
        if (lot.estValide()) {
            throw new LotPreselectionDejaValideException(lot.getIdLot());
        }

        // 6. Vérifier qu'aucune présélection n'existe déjà
        if (preselectionRepository.existeParCandidature(candidature.getIdCandidature())) {
            throw new PreselectionDejaExistanteException(candidature.getIdCandidature());
        }

        // 7. Création de la présélection
        String nouvelId = preselectionRepository.prochainId();
        Preselection preselection = new Preselection(
                nouvelId,
                LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE,
                request.getIdAgent(),
                candidature.getIdCandidature()
        );
        preselection.affecterAuLot(lot.getIdLot());
        preselectionRepository.sauvegarder(preselection);

        // 8. Le lot passe en cours de traitement
        lot.demarrer();
        lotPreselectionRepository.sauvegarder(lot);

        // 9. Mise à jour du statut de la candidature
        candidature.changerStatut(StatutCandidature.PRESELECTIONNEE);
        candidatureRepository.sauvegarder(candidature);

        // 10. Réponse
        return new PreselectionnerResponse(
                preselection.getIdPreselection(),
                preselection.getDatePreselection(),
                preselection.getStatut(),
                preselection.getIdCandidature()
        );
    }

    private OffresStages offreDeLaCandidature(Candidature candidature) {
        Publication publication = publicationRepository
                .trouverParId(candidature.getIdPublication())
                .orElseThrow(() -> new CandidatureNonPreselectionnableException(
                        candidature.getIdCandidature(), "PUBLICATION INTROUVABLE"));
        return offreRepository.trouverParId(publication.getIdOffre())
                .orElseThrow(() -> new OffreNonClotureeException(publication.getIdOffre()));
    }
}
