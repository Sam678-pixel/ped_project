package fonea.ped.usecase.utilisateur;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cas d'usage de consultation des traces d'administration RBAC (module F). */
@Service
@Transactional
public class Historique {

    private final HistoriqueRepository historiqueRepository;

    public Historique(HistoriqueRepository historiqueRepository) {
        this.historiqueRepository = Objects.requireNonNull(historiqueRepository,
                "Le dépôt d'historique est obligatoire.");
    }

    /** Consulter l'ensemble des événements de sécurité enregistrés. */
    public List<HistoriqueEvenement> consulterJournalAudit() {
        return historiqueRepository.consulterJournalAudit();
    }

    public HistoriqueEvenement enregistrer(HistoriqueEvenement evenement) {
        return historiqueRepository.enregistrer(Objects.requireNonNull(evenement));
    }

    /** Consulter les changements effectués sur un rôle. */
    public List<HistoriqueEvenement> consulterHistoriqueRole(String idRole) {
        return historiqueRepository.consulterHistoriqueRole(idRole);
    }

    /** Consulter les changements effectués sur une permission. */
    public List<HistoriqueEvenement> consulterHistoriquePermission(String idPermission) {
        return historiqueRepository.consulterHistoriquePermission(idPermission);
    }

    /** Consulter les changements effectués sur un compte utilisateur. */
    public List<HistoriqueEvenement> consulterHistoriqueUtilisateur(String idUtilisateur) {
        return historiqueRepository.consulterHistoriqueUtilisateur(idUtilisateur);
    }

    /** Consulter les changements d'affectation de rôle d'un utilisateur. */
    public List<HistoriqueEvenement> consulterHistoriqueAffectation(String idUtilisateur) {
        return historiqueRepository.consulterHistoriqueAffectation(idUtilisateur);
    }

    /** Consulter les actions réalisées par un administrateur. */
    public List<HistoriqueEvenement> consulterActionsAdministrateur(String idAdministrateur) {
        return historiqueRepository.consulterActionsAdministrateur(idAdministrateur);
    }
}
