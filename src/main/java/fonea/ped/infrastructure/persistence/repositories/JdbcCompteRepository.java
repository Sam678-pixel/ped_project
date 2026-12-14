package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.entity.securite.Compte;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.usecase.compte.CompteRepository;
import fonea.ped.usecase.compte.SessionActive;
import fonea.ped.usecase.compte.TentativeConnexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** Persistance JDBC des comptes et des métadonnées de sécurité de session. */
@Repository
public class JdbcCompteRepository implements CompteRepository {

    @Override
    public Compte sauvegarder(Compte compte) {
        String id = compte.getIdCompte() == null || compte.getIdCompte().isBlank()
                ? UUID.randomUUID().toString() : compte.getIdCompte();
        String sql = "INSERT INTO Compte (idCompte, idAgent, login, password, profil) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE idAgent=VALUES(idAgent), login=VALUES(login), "
                + "password=VALUES(password), profil=VALUES(profil)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, compte.getIdAgent()); ps.setString(3, compte.getLogin());
            ps.setString(4, compte.getPassword()); ps.setString(5, compte.getProfil()); ps.executeUpdate();
            return new Compte(id, compte.getIdAgent(), compte.getLogin(), compte.getPassword(), compte.getProfil());
        } catch (SQLException e) { throw new IllegalStateException("Échec d'enregistrement du compte.", e); }
    }

    @Override public Optional<Compte> trouverParId(String idCompte) {
        return trouver("SELECT * FROM Compte WHERE idCompte = ?", idCompte);
    }

    @Override public Optional<Compte> trouverParLogin(String login) {
        return trouver("SELECT * FROM Compte WHERE login = ?", login);
    }

    private Optional<Compte> trouver(String sql, String valeur) {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, valeur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new Compte(rs.getString("idCompte"), rs.getString("idAgent"),
                        rs.getString("login"), rs.getString("password"), rs.getString("profil"))) : Optional.empty();
            }
        } catch (SQLException e) { throw new IllegalStateException("Échec de lecture du compte.", e); }
    }

    @Override public void supprimer(String idCompte) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Compte WHERE idCompte = ?")) {
            ps.setString(1, idCompte); ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException("Échec de suppression du compte.", e); }
    }

    @Override public List<SessionActive> consulterSessionsActives(String idUtilisateur) {
        String sql = "SELECT idSession, idUtilisateur, dateOuverture, dateExpiration, adresseIp, userAgent "
                + "FROM SessionUtilisateur WHERE idUtilisateur = ? AND revoquee = FALSE "
                + "AND dateExpiration > CURRENT_TIMESTAMP ORDER BY dateOuverture DESC";
        List<SessionActive> sessions = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) sessions.add(new SessionActive(rs.getString("idSession"),
                        rs.getString("idUtilisateur"), date(rs, "dateOuverture"), date(rs, "dateExpiration"),
                        rs.getString("adresseIp"), rs.getString("userAgent")));
            }
            return List.copyOf(sessions);
        } catch (SQLException e) { throw new IllegalStateException("Échec de lecture des sessions.", e); }
    }

    @Override public boolean revoquerSessionUtilisateur(String idUtilisateur, String idSession) {
        return update("UPDATE SessionUtilisateur SET revoquee = TRUE WHERE idUtilisateur = ? "
                + "AND idSession = ? AND revoquee = FALSE", idUtilisateur, idSession) > 0;
    }

    @Override public int revoquerToutesSessions(String idUtilisateur) {
        return update("UPDATE SessionUtilisateur SET revoquee = TRUE WHERE idUtilisateur = ? "
                + "AND revoquee = FALSE AND dateExpiration > CURRENT_TIMESTAMP", idUtilisateur);
    }

    @Override public List<TentativeConnexion> consulterTentativesConnexion(String idUtilisateur) {
        String sql = "SELECT idTentative, identifiant, dateTentative, reussie, adresseIp, motif, suspecte "
                + "FROM TentativeConnexion WHERE idUtilisateur = ? ORDER BY dateTentative DESC LIMIT 200";
        List<TentativeConnexion> attempts = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) attempts.add(tentative(rs));
            }
            return List.copyOf(attempts);
        } catch (SQLException e) { throw new IllegalStateException("Échec de lecture des tentatives.", e); }
    }

    @Override public List<TentativeConnexion> consulterConnexionsSuspectes() {
        String sql = "SELECT idTentative, identifiant, dateTentative, reussie, adresseIp, motif, suspecte "
                + "FROM TentativeConnexion WHERE suspecte = TRUE ORDER BY dateTentative DESC LIMIT 500";
        List<TentativeConnexion> attempts = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) attempts.add(tentative(rs));
            return List.copyOf(attempts);
        } catch (SQLException e) { throw new IllegalStateException("Échec de lecture des connexions suspectes.", e); }
    }

    @Override public void verrouillerCompte(String idUtilisateur, LocalDateTime jusqua, String motif) {
        if (idUtilisateur == null || idUtilisateur.isBlank() || jusqua == null || jusqua.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Utilisateur et date future de verrouillage obligatoires.");
        String sql = "INSERT INTO VerrouillageUtilisateur (idUtilisateur, verrouilleJusqua, motif) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE verrouilleJusqua=VALUES(verrouilleJusqua), motif=VALUES(motif)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur); ps.setTimestamp(2, Timestamp.valueOf(jusqua)); ps.setString(3, motif);
            ps.executeUpdate();
            try (PreparedStatement revoke = c.prepareStatement(
                    "UPDATE SessionUtilisateur SET revoquee = TRUE WHERE idUtilisateur = ? AND revoquee = FALSE")) {
                revoke.setString(1, idUtilisateur);
                revoke.executeUpdate();
            }
        } catch (SQLException e) { throw new IllegalStateException("Échec du verrouillage du compte.", e); }
    }

    @Override public void enregistrerSession(SessionActive session) {
        String sql = "INSERT INTO SessionUtilisateur (idSession, idUtilisateur, dateOuverture, dateExpiration, "
                + "adresseIp, userAgent, revoquee) VALUES (?, ?, ?, ?, ?, ?, FALSE)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, session.idSession()); ps.setString(2, session.idUtilisateur());
            ps.setTimestamp(3, Timestamp.valueOf(session.ouverteLe())); ps.setTimestamp(4, Timestamp.valueOf(session.expireLe()));
            ps.setString(5, session.adresseIp()); ps.setString(6, session.userAgent()); ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException("Échec d'enregistrement de session.", e); }
    }

    @Override public boolean sessionActive(String idSession) {
        String sql = "SELECT 1 FROM SessionUtilisateur WHERE idSession = ? AND revoquee = FALSE "
                + "AND dateExpiration > CURRENT_TIMESTAMP";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idSession); try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new IllegalStateException("Échec de vérification de session.", e); }
    }

    @Override public void enregistrerTentative(String identifiant, boolean reussie, String ip, String motif) {
        String sql = "INSERT INTO TentativeConnexion (idUtilisateur, identifiant, dateTentative, reussie, "
                + "adresseIp, motif, suspecte) SELECT idUtilisateur, ?, CURRENT_TIMESTAMP, ?, ?, ?, "
                + "(NOT ? AND (SELECT COUNT(*) FROM (SELECT idTentative FROM TentativeConnexion "
                + "WHERE identifiant = ? AND reussie = FALSE AND dateTentative >= DATE_SUB(CURRENT_TIMESTAMP, "
                + "INTERVAL 15 MINUTE)) e) >= 4) FROM Utilisateur WHERE email = ? OR idUtilisateur = ? LIMIT 1";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, identifiant); ps.setBoolean(2, reussie); ps.setString(3, ip); ps.setString(4, motif);
            ps.setBoolean(5, reussie); ps.setString(6, identifiant);
            ps.setString(7, identifiant); ps.setString(8, identifiant);
            int inserted = ps.executeUpdate();
            if (inserted == 0) {
                String fallback = "INSERT INTO TentativeConnexion (identifiant, dateTentative, reussie, adresseIp, motif, suspecte) "
                        + "VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?, FALSE)";
                try (PreparedStatement fallbackPs = c.prepareStatement(fallback)) {
                    fallbackPs.setString(1, identifiant); fallbackPs.setBoolean(2, reussie);
                    fallbackPs.setString(3, ip); fallbackPs.setString(4, motif); fallbackPs.executeUpdate();
                }
            }
        } catch (SQLException e) { throw new IllegalStateException("Échec d'enregistrement de tentative.", e); }
    }

    @Override public boolean compteVerrouille(String idUtilisateur) {
        String sql = "SELECT 1 FROM VerrouillageUtilisateur WHERE idUtilisateur = ? AND verrouilleJusqua > CURRENT_TIMESTAMP";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idUtilisateur); try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new IllegalStateException("Échec de vérification de verrouillage.", e); }
    }

    private int update(String sql, String... args) {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setString(i + 1, args[i]);
            return ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException("Échec de mise à jour de session.", e); }
    }

    private TentativeConnexion tentative(ResultSet rs) throws SQLException {
        return new TentativeConnexion(Long.toString(rs.getLong("idTentative")), rs.getString("identifiant"),
                date(rs, "dateTentative"), rs.getBoolean("reussie"), rs.getString("adresseIp"),
                rs.getString("motif"), rs.getBoolean("suspecte"));
    }

    private LocalDateTime date(ResultSet rs, String field) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(field);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
