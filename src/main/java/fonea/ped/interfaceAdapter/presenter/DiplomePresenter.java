package fonea.ped.interfaceAdapter.presenter;

import fonea.ped.interfaceAdapter.presenter.DiplomeViewModel;
import fonea.ped.usecase.diplome.CreerDiplomeResponse;

import java.time.format.DateTimeFormatter;

/**
 * Presenter pour le module DiplÃ´me.
 */
public class DiplomePresenter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public DiplomeViewModel presenterCreation(CreerDiplomeResponse response) {
        DiplomeViewModel vm = new DiplomeViewModel();
        vm.setId(String.valueOf(response.getIdDiplome()));
        vm.setNom(response.getNom());
        vm.setPrenom(response.getPrenom());
        vm.setDateNaissance(response.getDateNaissance() != null
                ? response.getDateNaissance().format(DATE_FORMAT) : "â€”");
        vm.setAge(response.getAge() + " ans");
        vm.setMessage("âœ… DiplÃ´mÃ© crÃ©Ã© avec succÃ¨s.");
        return vm;
    }
}


