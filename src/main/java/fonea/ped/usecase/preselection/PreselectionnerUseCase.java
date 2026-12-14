package fonea.ped.usecase.preselection;

import java.time.LocalDate;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.CandidatureHorsLotException;
import fonea.ped.entity.exceptions.CandidatureIncompleteException;
import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.CandidatureNonPreselectionnableException;
import fonea.ped.entity.exceptions.LotPreselectionDejaValideException;
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.exceptions.PreselectionDejaExistanteException;

import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.Preselection;

import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PrÃ©sÃ©lection d'une candidature par l'agent en charge de son lot (RG-30,
 * RG-31, RG-33).
 *
 * <p>La prÃ©sÃ©lection ne commence qu'aprÃ¨s la clÃ´ture de l'offre (RG-30) et la
 * candidature doit appartenir Ã  un lot affectÃ© Ã  l'agent appelant.</p>
 */
@Service
@Transactional
public class PreselectionnerUseCase {

    private final CandidatureRepository candidatureRepository;
    private final PreselectionRepository preselectionRepository;
    private final PublicationRepository publicationRepository;
    private final OffreRepository offreRepository;
    private final ServiceClotureOffres serviceClotureOffres;

    public PreselectionnerUseCase(CandidatureRepository candidatureRepository,
                                  PreselectionRepository preselectionRepository,
                                  PublicationRepository publicationRepository,
                                  OffreRepository offreRepository,
                                  ServiceClotureOffres serviceClotureOffres) {
        this.candidatureRepository = candidatureRepository;
        this.preselectionRepository = preselectionRepository;
        this.publicationRepository = publicationRepository;
        this.offreRepository = offreRepository;
        this.serviceClotureOffres = serviceClotureOffres;
    }

    public PreselectionnerResponse executer(PreselectionnerRequest request) {

        // 1. VÃ©rifier l'existence de la candidature
        Candidature candidature = candidatureRepository.trouverParId(request.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(request.getIdCandidature()));

        // 2. VÃ©rifier que la candidature est complÃ¨te
        if (!candidature.sontDocumentsComplets()) {
            throw new CandidatureIncompleteException(candidature.getIdCandidature());
        }

        // 3. VÃ©rifier le statut de la candidature
        StatutCandidature statut = candidature.getStatutCandidature();
        if (statut != StatutCandidature.EN_ATTENTE) {
            throw new CandidatureNonPreselectionnableException(
                    candidature.getIdCandidature(), statut.name());
        }

        // 4. RG-30 : l'offre doit Ãªtre clÃ´turÃ©e (clÃ´ture paresseuse comprise)
        OffresStages offre = offreDeLaCandidature(candidature);
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (offre.getStatutOffre() != StatutOffre.CLOTUREE) {
            throw new OffreNonClotureeException(offre.getIdOffre());
        }

        // 5. RG-31/RG-33 : la candidature doit appartenir Ã  un lot de l'agent
        LotPreselection lot = preselectionRepository
                .trouverLotParCandidature(candidature.getIdCandidature())
                .orElseThrow(() -> new CandidatureHorsLotException(
                        candidature.getIdCandidature()));
        if (!lot.getIdAgent().equals(request.getIdAgent())) {
            throw new CandidatureHorsLotException(
                    candidature.getIdCandidature(), request.getIdAgent());
        }
        if (lot.estValide()) {
            throw new LotPreselectionDejaValideException(lot.getIdLot());
        }

        // 6. VÃ©rifier qu'aucune prÃ©sÃ©lection n'existe dÃ©jÃ 
        if (preselectionRepository.existeParCandidature(candidature.getIdCandidature())) {
            throw new PreselectionDejaExistanteException(candidature.getIdCandidature());
        }

        // 7. CrÃ©ation de la prÃ©sÃ©lection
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
        preselectionRepository.sauvegarder(lot);

        // 9. Mise Ã  jour du statut de la candidature
        candidature.changerStatut(StatutCandidature.PRESELECTIONNEE);
        candidatureRepository.sauvegarder(candidature);

        // 10. RÃ©ponse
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




