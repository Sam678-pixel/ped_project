package fonea.ped.usecase.parametres;

import java.time.LocalDateTime;

public record LogSysteme(LocalDateTime date, String niveau, String composant, String message) {
}
