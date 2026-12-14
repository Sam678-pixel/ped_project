package fonea.ped.usecase.parametres;

import java.time.LocalDateTime;

/** État synthétique du système au moment de la consultation. */
public record EtatSysteme(
        String statut,
        boolean baseDisponible,
        LocalDateTime consulteLe,
        String version) {
}
