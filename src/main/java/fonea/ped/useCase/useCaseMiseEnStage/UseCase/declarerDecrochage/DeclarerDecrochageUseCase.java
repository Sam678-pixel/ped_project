package fonea.ped.useCase.useCaseMiseEnStage.UseCase.declarerDecrochage;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.MiseEnStage.Decrochage;
import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.domain.MiseEnStage.StatutStage;
import fonea.ped.domain.exceptions.DecrochageDejaDeclareException;
import fonea.ped.domain.exceptions.DecrochageImpossibleException;
import fonea.ped.domain.exceptions.EntrepriseIntrouvableException;
import fonea.ped.domain.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.domain.exceptions.RaisonDecrochageObligatoireException;
import fonea.ped.useCase.useCaseEntreprise.port.EntrepriseRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.DecrochageRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;

/**
 * Déclaration d'un décrochage par l'entreprise (RG-47).
 *
 * <p>Seule l'entreprise propriétaire du stage peut déclarer la démission du
 * diplômé, avec un motif du référentiel. L'auteur et le motif sont conservés
 * pour l'audit.</p>
 */
@Service
@Transactional
public class DeclarerDecrochageUseCase {

    private final MiseEnStageRepository miseEnStageRepository;
    private final DecrochageRepository decrochageRepository;
    private final EntrepriseRepository entrepriseRepository;

    public DeclarerDecrochageUseCase(MiseEnStageRepository miseEnStageRepository,
                                     DecrochageRepository decrochageRepository,
                                     EntrepriseRepository entrepriseRepository) {
        this.miseEnStageRepository = miseEnStageRepository;
        this.decrochageRepository = decrochageRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    public DeclarerDecrochageResponse executer(DeclarerDecrochageRequest request) {

        // 1. Vérifier l'existence de la mise en stage.
        MiseEnStage miseEnStage = miseEnStageRepository.trouverParId(request.getIdMiseStage())
                .orElseThrow(() -> new MiseEnStageIntrouvableException(request.getIdMiseStage()));

        // 2. Vérifier le statut de la mise en stage.
        StatutStage statut = miseEnStage.getStatutStage();
        if (statut != StatutStage.EN_COURS) {
            throw new DecrochageImpossibleException(miseEnStage.getIdMiseStage(), statut.name());
        }

        // 3. Vérifier qu'aucun décrochage n'existe déjà.
        if (decrochageRepository.existeParMiseEnStage(miseEnStage.getIdMiseStage())) {
            throw new DecrochageDejaDeclareException(miseEnStage.getIdMiseStage());
        }

        // 4. Vérifier le motif du référentiel.
        if (request.getRaison() == null) {
            throw new RaisonDecrochageObligatoireException();
        }

        // 5. Vérifier l'entreprise propriétaire.
        if (request.getIdEntreprise() == null
                || !entrepriseRepository.existeParId(request.getIdEntreprise())) {
            throw new EntrepriseIntrouvableException(request.getIdEntreprise());
        }

        // 6. Création du décrochage avec sa trace.
        Decrochage decrochage = new Decrochage(
                decrochageRepository.prochainId(),
                LocalDate.now(),
                miseEnStage.getIdMiseStage(),
                request.getIdAuteur(),
                request.getRaison().getIdMotifDecrochage(),
                request.getRaison().getLibelle()
        );
        decrochageRepository.sauvegarder(decrochage);

        // 7. Passage de la mise en stage au statut DECROCHAGE.
        miseEnStage.changerStatut(StatutStage.DECROCHAGE);
        miseEnStageRepository.sauvegarder(miseEnStage);

        return new DeclarerDecrochageResponse(
                decrochage.getIdDecrochage(),
                decrochage.getDateDecrochage(),
                decrochage.getIdMiseStage(),
                request.getRaison()
        );
    }
}
