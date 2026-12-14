package fonea.ped.usecase.selection;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.EntretienNonPlanifieException;
import fonea.ped.entity.exceptions.PreselectionIntrouvableException;
import fonea.ped.entity.exceptions.PreselectionNonValideeException;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.selection.ValiderSelectionRequest;
import fonea.ped.usecase.selection.ValiderSelectionResponse;
import fonea.ped.usecase.selection.ValiderSelectionUseCase;

/**
 * Validation d'une sÃ©lection Ã  partir de la prÃ©sÃ©lection (RG-39 Ã  RG-41).
 *
 * <p>ConservÃ© pour compatibilitÃ© de l'API historique : la sÃ©lection n'est plus
 * crÃ©Ã©e directement. Elle a Ã©tÃ© prÃ©parÃ©e par la planification d'un entretien
 * ({@code EN_ATTENTE}) puis confirmÃ©e ici aprÃ¨s l'entretien. Sans entretien
 * planifiÃ©, la validation est refusÃ©e.</p>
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



