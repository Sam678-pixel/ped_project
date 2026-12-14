package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.usecase.utilisateur.HistoriqueEvenement;
import fonea.ped.usecase.utilisateur.HistoriqueRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Persistance JDBC du journal d'audit RBAC. */
@Repository
public class JdbcHistoriqueRepository implements HistoriqueRepository {

    private static final String SELECT = "SELECT idEvenement, typeEvenement, entite, idEntite, "
            + "idAdministrateur, description, dateEvenement FROM HistoriqueAdministration ";

    @Override
    public HistoriqueEvenement enregistrer(HistoriqueEvenement event) {
        String sql = "INSERT INTO HistoriqueAdministration "
                + "(typeEvenement, entite, idEntite, idAdministrateur, description, dateEvenement) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, event.typeEvenement());
            statement.setString(2, event.entite());
            statement.setString(3, event.idEntite());
            statement.setString(4, event.idAdministrateur());
            statement.setString(5, event.description());
            statement.setTimestamp(6, Timestamp.valueOf(
                    event.dateEvenement() == null ? LocalDateTime.now() : event.dateEvenement()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                String id = keys.next() ? Long.toString(keys.getLong(1)) : null;
                return new HistoriqueEvenement(id, event.typeEvenement(), event.entite(), event.idEntite(),
                        event.idAdministrateur(), event.description(),
                        event.dateEvenement() == null ? LocalDateTime.now() : event.dateEvenement());
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Échec d'enregistrement du journal d'audit.", exception);
        }
    }

    @Override public List<HistoriqueEvenement> consulterJournalAudit() {
        return lire(SELECT + "ORDER BY dateEvenement DESC");
    }

    @Override public List<HistoriqueEvenement> consulterHistoriqueRole(String idRole) {
        return lireFiltre("entite = 'ROLE' AND idEntite = ?", idRole);
    }

    @Override public List<HistoriqueEvenement> consulterHistoriquePermission(String idPermission) {
        return lireFiltre("entite = 'PERMISSION' AND idEntite = ?", idPermission);
    }

    @Override public List<HistoriqueEvenement> consulterHistoriqueUtilisateur(String idUtilisateur) {
        return lireFiltre("entite = 'UTILISATEUR' AND idEntite = ?", idUtilisateur);
    }

    @Override public List<HistoriqueEvenement> consulterHistoriqueAffectation(String idUtilisateur) {
        return lireFiltre("entite = 'AFFECTATION' AND idEntite = ?", idUtilisateur);
    }

    @Override public List<HistoriqueEvenement> consulterActionsAdministrateur(String idAdministrateur) {
        return lireFiltre("idAdministrateur = ?", idAdministrateur);
    }

    private List<HistoriqueEvenement> lireFiltre(String condition, String valeur) {
        return lire(SELECT + "WHERE " + condition + " ORDER BY dateEvenement DESC", valeur);
    }

    private List<HistoriqueEvenement> lire(String sql, String... valeurs) {
        List<HistoriqueEvenement> result = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) statement.setString(i + 1, valeurs[i]);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Timestamp date = rows.getTimestamp("dateEvenement");
                    result.add(new HistoriqueEvenement(Long.toString(rows.getLong("idEvenement")),
                            rows.getString("typeEvenement"), rows.getString("entite"),
                            rows.getString("idEntite"), rows.getString("idAdministrateur"),
                            rows.getString("description"), date == null ? null : date.toLocalDateTime()));
                }
            }
            return List.copyOf(result);
        } catch (SQLException exception) {
            throw new IllegalStateException("Échec de consultation du journal d'audit.", exception);
        }
    }
}
