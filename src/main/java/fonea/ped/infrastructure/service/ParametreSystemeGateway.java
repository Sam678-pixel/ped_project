package fonea.ped.infrastructure.service;

import fonea.ped.infrastructure.securite.JwtService;
import fonea.ped.usecase.parametres.ConfigurationSecurite;
import fonea.ped.usecase.parametres.ErreurSysteme;
import fonea.ped.usecase.parametres.EtatBaseDonnees;
import fonea.ped.usecase.parametres.EtatService;
import fonea.ped.usecase.parametres.EtatSysteme;
import fonea.ped.usecase.parametres.LogSysteme;
import fonea.ped.usecase.parametres.ParametreSystemeRepository;
import fonea.ped.usecase.parametres.StatistiquesSysteme;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.logging.LogLevel;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Repository;

/** Adaptateur système pour la configuration autorisée et la supervision technique. */
@Repository
public class ParametreSystemeGateway implements ParametreSystemeRepository {

    private static final String NIVEAU_LOG = "logging.level.fonea.ped";
    private static final String LIMITE_LOGS = "ped.supervision.limite-logs";
    private static final Set<String> PARAMETRES_MODIFIABLES = Set.of(NIVEAU_LOG, LIMITE_LOGS);
    private static final DateTimeFormatter FORMAT_DATE_LOG =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT);

    private final Environment environment;
    private final DataSource dataSource;
    private final JwtService jwtService;
    private final String fichierLogs;
    private final String nomApplication;
    private volatile int limiteLogs;

    public ParametreSystemeGateway(Environment environment,
                                   DataSource dataSource,
                                   JwtService jwtService,
                                   @Value("${logging.file.name:}") String fichierLogs,
                                   @Value("${spring.application.name:ped}") String nomApplication,
                                   @Value("${ped.supervision.limite-logs:200}") int limiteLogs) {
        this.environment = environment;
        this.dataSource = dataSource;
        this.jwtService = jwtService;
        this.fichierLogs = fichierLogs;
        this.nomApplication = nomApplication;
        this.limiteLogs = Math.max(1, Math.min(limiteLogs, 1000));
    }

    @Override
    public Map<String, String> consulterParametresSysteme() {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("spring.application.name", nomApplication);
        result.put(NIVEAU_LOG, niveauJournalisation());
        result.put(LIMITE_LOGS, Integer.toString(limiteLogs));
        result.put("spring.profiles.active", String.join(",", environment.getActiveProfiles()));
        return Map.copyOf(result);
    }

    @Override
    public synchronized Map<String, String> modifierParametresSysteme(Map<String, String> parametres) {
        if (parametres == null || parametres.isEmpty()) {
            throw new IllegalArgumentException("Au moins un paramètre doit être fourni.");
        }
        for (String cle : parametres.keySet()) {
            if (!PARAMETRES_MODIFIABLES.contains(cle)) {
                throw new IllegalArgumentException("Paramètre non modifiable : " + cle);
            }
            if (parametres.get(cle) == null || parametres.get(cle).isBlank()) {
                throw new IllegalArgumentException("La valeur du paramètre " + cle + " est obligatoire.");
            }
        }

        String nouveauNiveau = parametres.get(NIVEAU_LOG);
        LogLevel logLevel = null;
        if (nouveauNiveau != null) {
            try {
                logLevel = LogLevel.valueOf(nouveauNiveau.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Niveau de journalisation invalide.", exception);
            }
        }
        Integer nouvelleLimite = null;
        if (parametres.containsKey(LIMITE_LOGS)) {
            try {
                nouvelleLimite = Integer.parseInt(parametres.get(LIMITE_LOGS));
                if (nouvelleLimite < 1 || nouvelleLimite > 1000) {
                    throw new IllegalArgumentException("La limite de logs doit être entre 1 et 1000.");
                }
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("La limite de logs doit être un entier.", exception);
            }
        }
        if (logLevel != null) {
            appliquerNiveauJournalisation(logLevel);
        }
        if (nouvelleLimite != null) {
            limiteLogs = nouvelleLimite;
        }
        return consulterParametresSysteme();
    }

    @Override
    public ConfigurationSecurite consulterConfigurationSecurite() {
        return new ConfigurationSecurite(Map.of(
                "ped.securite.expiration-minutes",
                Long.toString(jwtService.getExpirationSecondes() / 60)));
    }

    @Override
    public ConfigurationSecurite modifierConfigurationSecurite(ConfigurationSecurite configuration) {
        if (configuration == null || configuration.parametres().size() != 1
                || !configuration.parametres().containsKey("ped.securite.expiration-minutes")) {
            throw new IllegalArgumentException(
                    "Seule la durée d'expiration des jetons peut être modifiée via cette API.");
        }
        String minutes = configuration.parametres().get("ped.securite.expiration-minutes");
        try {
            jwtService.modifierExpirationMinutes(Long.parseLong(minutes));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("La durée d'expiration doit être un entier en minutes.", exception);
        }
        return consulterConfigurationSecurite();
    }

    @Override
    public EtatSysteme consulterEtatSysteme() {
        EtatBaseDonnees base = consulterEtatBaseDonnees();
        return new EtatSysteme(base.disponible() ? "OPERATIONNEL" : "DEGRADE",
                base.disponible(), LocalDateTime.now(), versionApplication());
    }

    @Override
    public List<EtatService> consulterEtatServices() {
        EtatBaseDonnees base = consulterEtatBaseDonnees();
        return List.of(
                new EtatService(nomApplication, "OPERATIONNEL",
                        "Application démarrée", LocalDateTime.now()),
                new EtatService("base-de-donnees", base.disponible() ? "OPERATIONNEL" : "INDISPONIBLE",
                        base.detail(), base.verifieLe()));
    }

    @Override
    public List<LogSysteme> consulterLogsSysteme() {
        return lireJournaux(false).stream()
                .map(ligne -> new LogSysteme(extraireDate(ligne), extraireNiveau(ligne),
                        nomApplication, ligne))
                .toList();
    }

    @Override
    public List<ErreurSysteme> consulterErreursSysteme() {
        return lireJournaux(true).stream()
                .map(ligne -> new ErreurSysteme(extraireDate(ligne), nomApplication,
                        extraireNiveau(ligne), ligne, null))
                .toList();
    }

    @Override
    public StatistiquesSysteme consulterStatistiquesSysteme() {
        Runtime runtime = Runtime.getRuntime();
        long memoireUtilisee = runtime.totalMemory() - runtime.freeMemory();
        Map<String, Long> compteurs = new LinkedHashMap<>();
        compteurs.put("uptimeMillis", java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime());
        compteurs.put("memoireUtiliseeOctets", memoireUtilisee);
        compteurs.put("memoireMaximaleOctets", runtime.maxMemory());
        compteurs.put("threadsActifs", (long) Thread.activeCount());
        compteurs.put("processeursDisponibles", (long) runtime.availableProcessors());
        return new StatistiquesSysteme(LocalDateTime.now(), compteurs);
    }

    @Override
    public EtatBaseDonnees consulterEtatBaseDonnees() {
        LocalDateTime verifieLe = LocalDateTime.now();
        long debut = System.nanoTime();
        try (var connexion = dataSource.getConnection()) {
            boolean disponible = connexion.isValid(2);
            long latence = (System.nanoTime() - debut) / 1_000_000;
            return new EtatBaseDonnees(disponible, verifieLe, latence,
                    disponible ? "Connexion SQL valide" : "La connexion SQL a échoué à la vérification.");
        } catch (Exception exception) {
            long latence = (System.nanoTime() - debut) / 1_000_000;
            return new EtatBaseDonnees(false, verifieLe, latence,
                    "Base de données indisponible : " + exception.getClass().getSimpleName());
        }
    }

    private List<String> lireJournaux(boolean erreursSeulement) {
        if (fichierLogs == null || fichierLogs.isBlank()) {
            return List.of();
        }
        Path chemin = Path.of(fichierLogs);
        if (!Files.isRegularFile(chemin)) {
            return List.of();
        }
        Deque<String> dernieresLignes = new ArrayDeque<>(limiteLogs);
        try (var lignes = Files.lines(chemin)) {
            lignes.forEach(ligne -> {
                if (erreursSeulement && !estErreur(ligne)) {
                    return;
                }
                if (dernieresLignes.size() == limiteLogs) {
                    dernieresLignes.removeFirst();
                }
                dernieresLignes.addLast(ligne);
            });
        } catch (IOException exception) {
            LoggerFactory.getLogger(getClass()).warn("Lecture des journaux impossible : {}", exception.getMessage());
            return List.of();
        }
        return new ArrayList<>(dernieresLignes);
    }

    private void appliquerNiveauJournalisation(LogLevel logLevel) {
        ch.qos.logback.classic.Logger logger =
                (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("fonea.ped");
        logger.setLevel(logLevel == LogLevel.OFF ? ch.qos.logback.classic.Level.OFF
                : ch.qos.logback.classic.Level.toLevel(logLevel.name()));
    }

    private String niveauJournalisation() {
        ch.qos.logback.classic.Logger logger =
                (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("fonea.ped");
        return logger.getEffectiveLevel().levelStr;
    }

    private boolean estErreur(String ligne) {
        String upper = ligne.toUpperCase(Locale.ROOT);
        return upper.contains(" ERROR ") || upper.contains(" FATAL ");
    }

    private String extraireNiveau(String ligne) {
        String upper = ligne.toUpperCase(Locale.ROOT);
        for (String niveau : List.of("ERROR", "WARN", "INFO", "DEBUG", "TRACE", "FATAL")) {
            if (upper.contains(" " + niveau + " ")) {
                return niveau;
            }
        }
        return "INCONNU";
    }

    private LocalDateTime extraireDate(String ligne) {
        if (ligne.length() < 23) {
            return null;
        }
        String date = ligne.substring(0, 23).replace('T', ' ');
        try {
            return LocalDateTime.parse(date, FORMAT_DATE_LOG);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private String versionApplication() {
        Package appPackage = getClass().getPackage();
        String version = appPackage == null ? null : appPackage.getImplementationVersion();
        return version == null ? "dev" : version;
    }
}
