package fonea.ped;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Point d'entrée de l'application PED.
 *
 * <p>{@code @EnableScheduling} active la clôture quotidienne des offres
 * arrivées à échéance (RG-18). La clôture paresseuse reste appliquée à chaque
 * lecture ou postulation, ce qui couvre le cas où la tâche n'a pas encore
 * tourné.</p>
 */
@SpringBootApplication
@EnableScheduling
public class PedApplication {

    public static void main(String[] args) {
        SpringApplication.run(PedApplication.class, args);
    }
}

