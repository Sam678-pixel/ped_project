package fonea.ped.useCase.useCaseRecrutement.useCase.selectionner;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.EntretienNonPlanifieException;
import fonea.ped.domain.exceptions.PreselectionIntrouvableException;
import fonea.ped.domain.exceptions.PreselectionNonValideeException;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionUseCase;

/**
 * Validation d'une sélection à partir de la présélection (RG-39 à RG-41).
 *
 * <p>Conservé pour compatibilité de l'API historique : la sélection n'est plus
 * créée directement. Elle a été préparée par la planification d'un entretien
 * ({@code EN_ATTENTE}) puis confirmée ici après l'entretien. Sans entretien
 * planifié, la validation est refusée.</p>
 */
@Service
@Transactional
public class SelectionnerUseCase {

    private final PreselectionRepository preselectionRepository;
    private final SelectionRepository selectionRepository;
    private final ValiderSelectionUseCase validerSelectionUseCase;

    public SelectionnerUseCase(PreselectionRepository preselectionRepository,
                               SelectionRepository selectionRepository,
                               ValiderSelectionUseCase validerSelectionUseCase) {
        this.preselectionRepository = preselectionRepository;
        this.selectionRepository = selectionRepository;
        this.validerSelectionUseCase = validerSelectionUseCase;
    }

    public SelectionnerResponse executer(SelectionnerRequest request) {
        Preselection preselection = preselectionRepository
                .trouverParId(request.getIdPreselection())
                .orElseThrow(() -> new PreselectionIntrouvableException(
                        request.getIdPreselection()));

        if (!preselection.estValidee()) {
            throw PreselectionNonValideeException.pourPreselection(
                    preselection.getIdPreselection());
        }

        Selection selection = selectionRepository
                .trouverParPreselection(preselection.getIdPreselection()).stream()
                .filter(candidate -> !candidate.estAnnulee())
                .findFirst()
                .orElseThrow(() -> new EntretienNonPlanifieException(
                        preselection.getIdPreselection()));

        ValiderSelectionResponse resultat = validerSelectionUseCase.executer(
                new ValiderSelectionRequest(selection.getIdSelection(), null));

        return new SelectionnerResponse(
                resultat.getIdSelection(),
                resultat.getDateSelection(),
                resultat.getStatutSelection(),
                resultat.getIdPreselection());
    }
}
