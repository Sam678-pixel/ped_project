package fonea.ped.interfaceAdapter.presenter;

import fonea.ped.interfaceAdapter.presenter.EntrepriseViewModel;
import fonea.ped.usecase.entreprise.CreerEntrepriseResponse;

/**
 * Presenter pour le module Entreprises.
 */
public class EntreprisePresenter {

    public EntrepriseViewModel presenterCreation(CreerEntrepriseResponse response) {
        EntrepriseViewModel vm = new EntrepriseViewModel();
        vm.setId(String.valueOf(response.getIdEntreprise()));
        vm.setRaisonSocial(response.getRaisonSocial());
        vm.setAdresse(response.getAdresse() != null ? response.getAdresse() : "â€”");
        vm.setNiu(response.getNiu() != null ? response.getNiu() : "â€”");
        vm.setIdSecteur(response.getIdUtilisateur() != null
                ? String.valueOf(response.getIdUtilisateur()) : "â€”");
        vm.setMessage("âœ… Entreprise crÃ©Ã©e avec succÃ¨s.");
        return vm;
    }
}


