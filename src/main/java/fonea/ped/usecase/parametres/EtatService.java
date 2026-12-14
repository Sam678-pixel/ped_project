package fonea.ped.usecase.parametres;

import java.time.LocalDateTime;

public record EtatService(String nom, String statut, String detail, LocalDateTime verifieLe) {
}
