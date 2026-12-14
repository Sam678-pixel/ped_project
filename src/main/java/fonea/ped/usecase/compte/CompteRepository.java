package fonea.ped.usecase.compte;

import fonea.ped.entity.securite.Compte;import java.time.LocalDateTime;import java.util.List;

import java.util.Optional;

/**
 * Port de sortie pour la persistance des comptes.
 */
public interface CompteRepository {

    Compte sauvegarder(Compte compte);

    Optional<Compte> trouverParId(String idCompte);

    Optional<Compte> trouverParLogin(String login);

    void supprimer(String idCompte);    List<SessionActive> consulterSessionsActives(String idCompte);    boolean revoquerSessionUtilisateur(String idCompte, String idSession);    int revoquerToutesSessions(String idCompte);    List<TentativeConnexion> consulterTentativesConnexion(String idCompte);    List<TentativeConnexion> consulterConnexionsSuspectes();    void verrouillerCompte(String idCompte, LocalDateTime verrouilleJusqua, String motif);    void enregistrerSession(SessionActive session);    boolean sessionActive(String idSession);    void enregistrerTentative(String identifiant, boolean reussie, String adresseIp, String motif);    boolean compteVerrouille(String idUtilisateur);
}
