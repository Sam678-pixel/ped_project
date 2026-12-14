package fonea.ped.usecase.parametres;

import java.util.Map;
import java.util.List;

/** Port d'accès à la configuration, aux règles de sécurité et à l'état du système. */
public interface ParametreSystemeRepository {

    Map<String, String> consulterParametresSysteme();

    Map<String, String> modifierParametresSysteme(Map<String, String> parametres);

    ConfigurationSecurite consulterConfigurationSecurite();

    ConfigurationSecurite modifierConfigurationSecurite(ConfigurationSecurite configuration);

    EtatSysteme consulterEtatSysteme();

    List<EtatService> consulterEtatServices();

    List<LogSysteme> consulterLogsSysteme();

    List<ErreurSysteme> consulterErreursSysteme();

    StatistiquesSysteme consulterStatistiquesSysteme();

    EtatBaseDonnees consulterEtatBaseDonnees();
}
