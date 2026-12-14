package fonea.ped.usecase.parametres;

import java.time.LocalDateTime;
import java.util.Map;

public record StatistiquesSysteme(LocalDateTime calculeLe, Map<String, Long> compteurs) {
    public StatistiquesSysteme {
        compteurs = compteurs == null ? Map.of() : Map.copyOf(compteurs);
    }
}
