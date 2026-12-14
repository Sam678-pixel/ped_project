package fonea.ped.interfaceAdapter.presenter;

import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.interfaceAdapter.presenter.ConventionViewModel;
import fonea.ped.usecase.convention.CreerConventionResponse;
import fonea.ped.usecase.convention.ResilierConventionResponse;

import java.time.format.DateTimeFormatter;

/**
 * Presenter pour le module Conventions.
 * Transforme les Response DTOs en ViewModels formates pour l'affichage.
 */
public class ConventionPresenter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ConventionViewModel presenterCreation(CreerConventionResponse response) {
        ConventionViewModel vm = new ConventionViewModel();
        vm.setId(String.valueOf(response.getIdConvention()));
        vm.setDateEffet(response.getDateEffet() != null
                ? response.getDateEffet().format(DATE_FORMAT) : "-");
        vm.setTauxFonea(formatTaux(response.getTauxFonea()));
        vm.setTauxEntreprise(formatTaux(response.getTauxEntreprise()));
        vm.setStatut(traduireStatut(response.getStatut()));
        vm.setMessage("Convention creee avec succes.");
        return vm;
    }

    public ConventionViewModel presenterResiliation(ResilierConventionResponse response) {
        ConventionViewModel vm = new ConventionViewModel();
        vm.setId(String.valueOf(response.getIdConvention()));
        vm.setDateResiliation(response.getDateResiliation() != null
                ? response.getDateResiliation().format(DATE_FORMAT) : "-");
        vm.setMotif(response.getMotif());
        vm.setInitiateur(response.getInitiateur());
        vm.setStatut("Resiliee");
        vm.setMessage("Convention resiliee. Offres annulees : "
                + (response.getOffresAnnulees() != null ? response.getOffresAnnulees().size() : 0)
                + ", candidatures annulees : " + response.getCandidaturesAnnulees());
        return vm;
    }

    // ---- Helpers ----

    private String formatTaux(Double taux) {
        if (taux == null) return "-";
        return String.format("%.2f %%", taux);
    }

    private String traduireStatut(StatutConvention statut) {
        if (statut == null) return "Inconnu";
        return switch (statut) {
            case ACTIVE -> "Active";
            case RESILIEE -> "Resiliee";
        };
    }
}


