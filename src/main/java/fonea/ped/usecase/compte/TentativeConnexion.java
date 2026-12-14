package fonea.ped.usecase.compte;

import java.time.LocalDateTime;

/** Trace d'une tentative d'authentification. */
public record TentativeConnexion(
        String idTentative,
        String identifiantConnexion,
        LocalDateTime dateTentative,
        boolean reussie,
        String adresseIp,
        String motif,
        boolean suspecte) {
}
