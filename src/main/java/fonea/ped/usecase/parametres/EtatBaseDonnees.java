package fonea.ped.usecase.parametres;

import java.time.LocalDateTime;

public record EtatBaseDonnees(
        boolean disponible,
        LocalDateTime verifieLe,
        long latenceMillis,
        String detail) {
}
