package fonea.ped.usecase.miseEnStage;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.MiseEnStage.Decrochage;
import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.DecrochageDejaDeclareException;
import fonea.ped.entity.exceptions.DecrochageImpossibleException;
import fonea.ped.entity.exceptions.EntrepriseIntrouvableException;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.entity.exceptions.RaisonDecrochageObligatoireException;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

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
    private final EntrepriseRepository entrepriseRepository;

    public DeclarerDecrochageUseCase(MiseEnStageRepository miseEnStageRepository,
                                     EntrepriseRepository entrepriseRepository) {
        this.miseEnStageRepository = miseEnStageRepository;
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
        if (miseEnStageRepository.existeDecrochageParMiseEnStage(miseEnStage.getIdMiseStage())) {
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
                miseEnStageRepository.prochainIdDecrochage(),
                LocalDate.now(),
                miseEnStage.getIdMiseStage(),
                request.getIdAuteur(),
                request.getRaison().getIdMotifDecrochage(),
                request.getRaison().getLibelle()
        );
        miseEnStageRepository.sauvegarder(decrochage);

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



