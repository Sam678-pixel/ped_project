package fonea.ped.interfaceAdapter.gateways;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import fonea.ped.entity.securite.Notification;
import fonea.ped.usecase.notification.DiffusionNotifications;

/**
 * Diffusion temps réel des notifications par Server-Sent Events (RG-57).
 *
 * <p>Les clients web et mobile ouvrent un flux {@code text/event-stream} et
 * reçoivent chaque notification dès son enregistrement. Un flux est isolé par
 * utilisateur. Si l'envoi échoue (client déconnecté), l'abonnement est retiré :
 * la notification reste disponible via l'API REST.</p>
 */
@Component
public class SseDiffusionNotifications implements DiffusionNotifications {

    /** Durée de vie d'un flux : 30 minutes, le client se réabonne ensuite. */
    private static final long DUREE_FLUX_MS = 30L * 60L * 1000L;

    private static final Logger JOURNAL =
            LoggerFactory.getLogger(SseDiffusionNotifications.class);

    private final Map<String, List<SseEmitter>> abonnes = new ConcurrentHashMap<>();

    /** Ouvre un flux pour l'utilisateur et renvoie l'émetteur à Spring MVC. */
    public SseEmitter abonner(String idUtilisateur) {
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw new IllegalArgumentException(
                    "L'utilisateur abonné au flux de notifications est obligatoire.");
        }
        SseEmitter emetteur = new SseEmitter(DUREE_FLUX_MS);
        abonnes.computeIfAbsent(idUtilisateur, cle -> new CopyOnWriteArrayList<>())
                .add(emetteur);

        emetteur.onCompletion(() -> retirer(idUtilisateur, emetteur));
        emetteur.onTimeout(() -> retirer(idUtilisateur, emetteur));
        emetteur.onError(erreur -> retirer(idUtilisateur, emetteur));

        try {
            emetteur.send(SseEmitter.event().name("connexion").data("flux-ouvert"));
        } catch (IOException | IllegalStateException e) {
            retirer(idUtilisateur, emetteur);
        }
        return emetteur;
    }

    @Override
    public void publier(String idUtilisateur, Notification notification) {
        if (idUtilisateur == null || notification == null) {
            return;
        }
        List<SseEmitter> cibles = abonnes.get(idUtilisateur);
        if (cibles == null || cibles.isEmpty()) {
            return;
        }
        NotificationDiffusee charge = new NotificationDiffusee(
                notification.getIdNotification(),
                notification.getTypeNotification(),
                notification.getMessage(),
                notification.getDateEnvoi(),
                notification.isLue());

        for (SseEmitter emetteur : cibles) {
            try {
                emetteur.send(SseEmitter.event()
                        .name("notification")
                        .data(charge));
            } catch (IOException | IllegalStateException e) {
                JOURNAL.debug("Flux de notifications fermé pour {} : {}",
                        idUtilisateur, e.getMessage());
                retirer(idUtilisateur, emetteur);
            }
        }
    }

    private void retirer(String idUtilisateur, SseEmitter emetteur) {
        List<SseEmitter> flux = abonnes.get(idUtilisateur);
        if (flux == null) {
            return;
        }
        flux.remove(emetteur);
        if (flux.isEmpty()) {
            abonnes.remove(idUtilisateur, flux);
        }
    }

    /** Nombre de flux ouverts pour un utilisateur (observabilité et tests). */
    public int nombreAbonnes(String idUtilisateur) {
        List<SseEmitter> flux = abonnes.get(idUtilisateur);
        return flux == null ? 0 : flux.size();
    }

    /** Charge utile minimale du flux, sans exposer l'identifiant du destinataire. */
    public record NotificationDiffusee(String idNotification,
                                       String typeNotification,
                                       String message,
                                       LocalDateTime dateEnvoi,
                                       boolean lue) {
    }
}


