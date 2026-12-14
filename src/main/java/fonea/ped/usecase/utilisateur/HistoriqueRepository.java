package fonea.ped.usecase.utilisateur;

import java.util.List;

/** Port de lecture des journaux et historiques d'administration RBAC. */
public interface HistoriqueRepository {

    HistoriqueEvenement enregistrer(HistoriqueEvenement evenement);

    List<HistoriqueEvenement> consulterJournalAudit();

    List<HistoriqueEvenement> consulterHistoriqueRole(String idRole);

    List<HistoriqueEvenement> consulterHistoriquePermission(String idPermission);

    List<HistoriqueEvenement> consulterHistoriqueUtilisateur(String idUtilisateur);

    List<HistoriqueEvenement> consulterHistoriqueAffectation(String idUtilisateur);

    List<HistoriqueEvenement> consulterActionsAdministrateur(String idAdministrateur);
}
