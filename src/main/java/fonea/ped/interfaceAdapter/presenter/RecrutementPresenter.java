package fonea.ped.interfaceAdapter.presenter;

import fonea.ped.interfaceAdapter.presenter.CandidatureViewModel;
import fonea.ped.usecase.candidature.PostulerResponse;
import fonea.ped.usecase.preselection.PreselectionnerResponse;
import fonea.ped.usecase.selection.SelectionnerResponse;

import java.time.format.DateTimeFormatter;

/**
 * Presenter pour le module Recrutement.
 * Couvre : postuler, prÃ©sÃ©lectionner, sÃ©lectionner.
 */
public class RecrutementPresenter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CandidatureViewModel presenterPostulation(PostulerResponse response) {
        CandidatureViewModel vm = new CandidatureViewModel();
        vm.setId(String.valueOf(response.getIdCandidature()));
        vm.setDateDepot(response.getDateDepot() != null
                ? response.getDateDepot().format(DATE_FORMAT) : "â€”");
        vm.setStatut(response.getStatutCandidature() != null
                ? response.getStatutCandidature().name() : "â€”");
        vm.setIdDiplome(String.valueOf(response.getIdDiplome()));
        vm.setIdPublication(String.valueOf(response.getIdPublication()));
        vm.setMessage("âœ… Candidature dÃ©posÃ©e avec succÃ¨s.");
        return vm;
    }

    public CandidatureViewModel presenterPreselection(PreselectionnerResponse response) {
        CandidatureViewModel vm = new CandidatureViewModel();
        vm.setId(String.valueOf(response.getIdPreselection()));
        vm.setDateDepot(response.getDatePreselection() != null
                ? response.getDatePreselection().format(DATE_FORMAT) : "â€”");
        vm.setStatut(response.getStatut() != null ? response.getStatut().name() : "â€”");
        vm.setIdCandidature(String.valueOf(response.getIdCandidature()));
        vm.setMessage("âœ… Candidature prÃ©sÃ©lectionnÃ©e.");
        return vm;
    }

    public CandidatureViewModel presenterSelection(SelectionnerResponse response) {
        CandidatureViewModel vm = new CandidatureViewModel();
        vm.setId(String.valueOf(response.getIdSelection()));
        vm.setDateDepot(response.getDateSelection() != null
                ? response.getDateSelection().format(DATE_FORMAT) : "â€”");
        vm.setStatut(response.getStatutSelection() != null
                ? response.getStatutSelection().name() : "â€”");
        vm.setIdCandidature(String.valueOf(response.getIdPreselection()));
        vm.setMessage("âœ… Candidat sÃ©lectionnÃ©.");
        return vm;
    }
}


