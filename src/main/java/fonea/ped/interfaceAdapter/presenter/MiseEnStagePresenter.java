package fonea.ped.interfaceAdapter.presenter;

import fonea.ped.interfaceAdapter.presenter.MiseEnStageViewModel;
import fonea.ped.usecase.miseEnStage.DeclarerDecrochageResponse;
import fonea.ped.usecase.miseEnStage.MettreEnStageResponse;
import fonea.ped.usecase.miseEnStage.RenouvelerStageResponse;

import java.time.format.DateTimeFormatter;

/**
 * Presenter pour le module Mises en stage.
 */
public class MiseEnStagePresenter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public MiseEnStageViewModel presenterMiseEnStage(MettreEnStageResponse response) {
        MiseEnStageViewModel vm = new MiseEnStageViewModel();
        vm.setId(String.valueOf(response.getIdMiseStage()));
        vm.setDateDebut(response.getDateDebut() != null
                ? response.getDateDebut().format(DATE_FORMAT) : "â€”");
        vm.setDateFin(response.getDateFinStage() != null
                ? response.getDateFinStage().format(DATE_FORMAT) : "â€”");
        vm.setStatut(response.getStatutStage() != null
                ? response.getStatutStage().name() : "â€”");
        vm.setIdSelection(String.valueOf(response.getIdSelection()));
        vm.setMessage("âœ… Mise en stage crÃ©Ã©e.");
        return vm;
    }

    public MiseEnStageViewModel presenterRenouvellement(RenouvelerStageResponse response) {
        MiseEnStageViewModel vm = new MiseEnStageViewModel();
        vm.setId(String.valueOf(response.getIdRenouvellement()));
        vm.setDateDebut(response.getDateDebutStage() != null
                ? response.getDateDebutStage().format(DATE_FORMAT) : "â€”");
        vm.setDateFin(response.getDateFinStage() != null
                ? response.getDateFinStage().format(DATE_FORMAT) : "â€”");
        vm.setStatut(response.getStatutMiseStage() != null
                ? response.getStatutMiseStage().name() : "â€”");
        vm.setIdMiseStage(String.valueOf(response.getIdMiseStage()));
        vm.setMessage("âœ… Stage renouvelÃ©.");
        return vm;
    }

    public MiseEnStageViewModel presenterDecrochage(DeclarerDecrochageResponse response) {
        MiseEnStageViewModel vm = new MiseEnStageViewModel();
        vm.setId(String.valueOf(response.getIdDecrochage()));
        vm.setDateDebut(response.getDateDecrochage() != null
                ? response.getDateDecrochage().format(DATE_FORMAT) : "â€”");
        vm.setIdMiseStage(String.valueOf(response.getIdMiseStage()));
        vm.setRaison(response.getRaison());
        vm.setStatut("DÃ©crochÃ©");
        vm.setMessage("âœ… DÃ©crochage dÃ©clarÃ©.");
        return vm;
    }
}


