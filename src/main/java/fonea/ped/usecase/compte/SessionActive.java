package fonea.ped.usecase.compte;

import java.time.LocalDateTime;

/** Informations exposées sur une session encore valide. */
public record SessionActive(
        String idSession,
        String idUtilisateur,
        LocalDateTime ouverteLe,
        LocalDateTime expireLe,
        String adresseIp,
        String userAgent) {
}
