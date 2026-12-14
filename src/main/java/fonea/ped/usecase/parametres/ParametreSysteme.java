package fonea.ped.usecase.parametres;

import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cas d'usage de consultation et de modification de la configuration système. */
@Service
@Transactional
public class ParametreSysteme {

    private final ParametreSystemeRepository repository;

    public ParametreSysteme(ParametreSystemeRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Le dépôt de configuration est obligatoire.");
    }

    public Map<String, String> consulterParametresSysteme() {
        return repository.consulterParametresSysteme();
    }

    /** Le dépôt applique la liste des clés modifiables et refuse les paramètres protégés. */
    public Map<String, String> modifierParametresSysteme(Map<String, String> parametres) {
        exigerParametres(parametres);
        return repository.modifierParametresSysteme(parametres);
    }

    public ConfigurationSecurite consulterConfigurationSecurite() {
        return repository.consulterConfigurationSecurite();
    }

    /** La validation des règles modifiables est effectuée par le dépôt. */
    public ConfigurationSecurite modifierConfigurationSecurite(ConfigurationSecurite configuration) {
        Objects.requireNonNull(configuration, "La configuration de sécurité est obligatoire.");
        return repository.modifierConfigurationSecurite(configuration);
    }

    public EtatSysteme consulterEtatSysteme() {
        return repository.consulterEtatSysteme();
    }

    public java.util.List<EtatService> consulterEtatServices() {
        return repository.consulterEtatServices();
    }

    public java.util.List<LogSysteme> consulterLogsSysteme() {
        return repository.consulterLogsSysteme();
    }

    public java.util.List<ErreurSysteme> consulterErreursSysteme() {
        return repository.consulterErreursSysteme();
    }

    public StatistiquesSysteme consulterStatistiquesSysteme() {
        return repository.consulterStatistiquesSysteme();
    }

    public EtatBaseDonnees consulterEtatBaseDonnees() {
        return repository.consulterEtatBaseDonnees();
    }

    private void exigerParametres(Map<String, String> parametres) {
        Objects.requireNonNull(parametres, "Les paramètres à modifier sont obligatoires.");
        if (parametres.isEmpty() || parametres.keySet().stream().anyMatch(k -> k == null || k.isBlank())
                || parametres.values().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Les clés et valeurs des paramètres sont obligatoires.");
        }
    }
}
