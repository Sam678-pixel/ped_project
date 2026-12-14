package fonea.ped.interfaceAdapter.controller;

import fonea.ped.usecase.parametres.ConfigurationSecurite;
import fonea.ped.usecase.parametres.ErreurSysteme;
import fonea.ped.usecase.parametres.EtatBaseDonnees;
import fonea.ped.usecase.parametres.EtatService;
import fonea.ped.usecase.parametres.EtatSysteme;
import fonea.ped.usecase.parametres.LogSysteme;
import fonea.ped.usecase.parametres.ParametreSysteme;
import fonea.ped.usecase.parametres.StatistiquesSysteme;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API d'administration des paramètres et de supervision du système. */
@RestController
@RequestMapping("/api/systeme")
@PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
public class ParametreSystemeController {

    private final ParametreSysteme parametreSysteme;

    public ParametreSystemeController(ParametreSysteme parametreSysteme) {
        this.parametreSysteme = parametreSysteme;
    }

    @GetMapping("/parametres")
    public Map<String, String> consulterParametresSysteme() {
        return parametreSysteme.consulterParametresSysteme();
    }

    @PutMapping("/parametres")
    public Map<String, String> modifierParametresSysteme(@RequestBody Map<String, String> parametres) {
        return parametreSysteme.modifierParametresSysteme(parametres);
    }

    @GetMapping("/securite")
    public ConfigurationSecurite consulterConfigurationSecurite() {
        return parametreSysteme.consulterConfigurationSecurite();
    }

    @PutMapping("/securite")
    public ConfigurationSecurite modifierConfigurationSecurite(
            @RequestBody ConfigurationSecurite configuration) {
        return parametreSysteme.modifierConfigurationSecurite(configuration);
    }

    @GetMapping("/etat")
    public EtatSysteme consulterEtatSysteme() {
        return parametreSysteme.consulterEtatSysteme();
    }

    @GetMapping("/services")
    public List<EtatService> consulterEtatServices() {
        return parametreSysteme.consulterEtatServices();
    }

    @GetMapping("/logs")
    public List<LogSysteme> consulterLogsSysteme() {
        return parametreSysteme.consulterLogsSysteme();
    }

    @GetMapping("/erreurs")
    public List<ErreurSysteme> consulterErreursSysteme() {
        return parametreSysteme.consulterErreursSysteme();
    }

    @GetMapping("/statistiques")
    public StatistiquesSysteme consulterStatistiquesSysteme() {
        return parametreSysteme.consulterStatistiquesSysteme();
    }

    @GetMapping("/base-de-donnees")
    public EtatBaseDonnees consulterEtatBaseDonnees() {
        return parametreSysteme.consulterEtatBaseDonnees();
    }
}
