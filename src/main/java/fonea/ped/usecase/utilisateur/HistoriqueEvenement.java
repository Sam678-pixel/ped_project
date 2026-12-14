package fonea.ped.usecase.utilisateur;

import java.time.LocalDateTime;

/** Vue commune d'un événement d'audit ou d'historique RBAC. */
public record HistoriqueEvenement(
        String id,
        String typeEvenement,
        String entite,
        String idEntite,
        String idAdministrateur,
        String description,
        LocalDateTime dateEvenement) {
}
