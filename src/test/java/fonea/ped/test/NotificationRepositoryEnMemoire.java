package fonea.ped.test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import fonea.ped.entity.securite.Notification;
import fonea.ped.usecase.notification.NotificationRepository;
import fonea.ped.usecase.*;

/**
 * Implémentation en mémoire du port de notifications pour les tests.
 *
 * <p>Elle respecte le contrat du repository JDBC : les notifications d'un
 * utilisateur sont triées de la plus récente à la plus ancienne, l'acquittement
 * global ne touche que le destinataire visé et les identifiants sont uniques.</p>
 */
public class NotificationRepositoryEnMemoire implements NotificationRepository {

    private final Map<String, Notification> donnees = new LinkedHashMap<>();
    private int compteur;

    @Override
    public Notification sauvegarder(Notification notification) {
        donnees.put(notification.getIdNotification(), notification);
        return notification;
    }

    @Override
    public Optional<Notification> trouverParId(String idNotification) {
        return Optional.ofNullable(donnees.get(idNotification));
    }

    @Override
    public List<Notification> trouverParUtilisateur(String idUtilisateur) {
        List<Notification> resultats = new ArrayList<>();
        for (Notification notification : donnees.values()) {
            if (idUtilisateur != null && idUtilisateur.equals(notification.getIdUtilisateur())) {
                resultats.add(notification);
            }
        }
        resultats.sort(Comparator
                .comparing(Notification::getDateEnvoi,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .reversed());
        return resultats;
    }

    @Override
    public List<Notification> trouverToutes() {
        return List.copyOf(donnees.values());
    }

    @Override
    public long compterNonLues(String idUtilisateur) {
        return trouverParUtilisateur(idUtilisateur).stream()
                .filter(notification -> !notification.isLue())
                .count();
    }

    @Override
    public void marquerToutesLues(String idUtilisateur) {
        for (Notification notification : trouverParUtilisateur(idUtilisateur)) {
            notification.marquerLue();
            sauvegarder(notification);
        }
    }

    @Override
    public void supprimer(String idNotification) {
        donnees.remove(idNotification);
    }

    @Override
    public String prochainId() {
        return "NTF-" + (++compteur);
    }
}



