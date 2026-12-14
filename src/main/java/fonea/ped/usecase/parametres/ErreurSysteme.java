package fonea.ped.usecase.parametres;

import java.time.LocalDateTime;

public record ErreurSysteme(
        LocalDateTime date,
        String composant,
        String type,
        String message,
        String reference) {
}
