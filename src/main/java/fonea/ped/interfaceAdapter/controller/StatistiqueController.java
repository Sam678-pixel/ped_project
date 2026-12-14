package fonea.ped.interfaceAdapter.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.interfaceAdapter.controller.ApiDtos.StatistiqueVue;
import fonea.ped.usecase.StatistiquesResponse;
import fonea.ped.usecase.StatistiquesUseCase;

/**
 * Tableau de bord FONEA (RG-53).
 *
 * <p>Accessible aux profils qui portent {@code STATISTIQUES_CONSULTER} : DG,
 * directeur de la publication, responsable de la présélection et
 * administrateur (superutilisateur).</p>
 */
@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueController {

    private final StatistiquesUseCase statistiquesUseCase;

    public StatistiqueController(StatistiquesUseCase statistiquesUseCase) {
        this.statistiquesUseCase = statistiquesUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_STATISTIQUES_CONSULTER')")
    public StatistiqueVue getStatistiques() {
        StatistiquesResponse statistiques = statistiquesUseCase.executer();
        return new StatistiqueVue(
                statistiques.getNombreCandidatures(),
                statistiques.getCandidaturesParStatut(),
                statistiques.getNombreStagesEnCours(),
                statistiques.getNombreStagesTermines(),
                statistiques.getNombreDecrochages(),
                statistiques.getNombreInsertions(),
                statistiques.getTauxInsertion());
    }
}


