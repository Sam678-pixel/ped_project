package fonea.ped.interfaceAdapter.controller;

import fonea.ped.usecase.utilisateur.Historique;
import fonea.ped.usecase.utilisateur.HistoriqueEvenement;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API de consultation du journal d'audit RBAC. */
@RestController
@RequestMapping("/api/historique")
@PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
public class HistoriqueController {

    private final Historique historique;

    public HistoriqueController(Historique historique) {
        this.historique = historique;
    }

    @GetMapping
    public List<HistoriqueEvenement> consulterJournalAudit() {
        return historique.consulterJournalAudit();
    }

    @GetMapping("/roles/{idRole}")
    public List<HistoriqueEvenement> consulterHistoriqueRole(@PathVariable String idRole) {
        return historique.consulterHistoriqueRole(idRole);
    }

    @GetMapping("/permissions/{idPermission}")
    public List<HistoriqueEvenement> consulterHistoriquePermission(@PathVariable String idPermission) {
        return historique.consulterHistoriquePermission(idPermission);
    }

    @GetMapping("/utilisateurs/{idUtilisateur}")
    public List<HistoriqueEvenement> consulterHistoriqueUtilisateur(@PathVariable String idUtilisateur) {
        return historique.consulterHistoriqueUtilisateur(idUtilisateur);
    }

    @GetMapping("/affectations/{idUtilisateur}")
    public List<HistoriqueEvenement> consulterHistoriqueAffectation(@PathVariable String idUtilisateur) {
        return historique.consulterHistoriqueAffectation(idUtilisateur);
    }

    @GetMapping("/administrateurs/{idAdministrateur}")
    public List<HistoriqueEvenement> consulterActionsAdministrateur(@PathVariable String idAdministrateur) {
        return historique.consulterActionsAdministrateur(idAdministrateur);
    }
}
