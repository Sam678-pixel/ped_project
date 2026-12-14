package fonea.ped.usecase.parametres;

import java.util.Map;

/** Paramètres de sécurité exposés sans révéler de secret de signature ou mot de passe. */
public record ConfigurationSecurite(Map<String, String> parametres) {
    public ConfigurationSecurite {
        parametres = parametres == null ? Map.of() : Map.copyOf(parametres);
    }
}
