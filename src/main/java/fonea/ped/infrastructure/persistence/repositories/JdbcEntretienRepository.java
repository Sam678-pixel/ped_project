package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.RecrutementRowMappers;
import fonea.ped.usecase.entretien.EntretienRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implémentation JDBC du port EntretienRepository (RG-40).
 * SQL MySQL uniquement.
 */
public class JdbcEntretienRepository implements EntretienRepository {

    private static final String SQL_SAVE = """
        INSERT INTO entretien (idEntretien, dateHeure, statut, idSelection, idAuteur, motif)
        VALUES (?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            dateHeure = VALUES(dateHeure),
            statut = VALUES(statut),
            idSelection = VALUES(idSelection),
            idAuteur = VALUES(idAuteur),
            motif = VALUES(motif)
        """;

    private static final String SQL_FIND_ID =
        "SELECT * FROM entretien WHERE idEntretien = ?";

    private static final String SQL_FIND_BY_SELECTION =
        "SELECT * FROM entretien WHERE idSelection = ? ORDER BY dateHeure";

    private static final String SQL_FIND_ALL =
        "SELECT * FROM entretien ORDER BY dateHeure";

    @Override
    public Entretien sauvegarder(Entretien entretien) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {

            ps.setString(1, entretien.getIdEntretien());
            ps.setTimestamp(2, Timestamp.valueOf(entretien.getDateHeure()));
            ps.setString(3, entretien.getStatut().name());
            ps.setString(4, entretien.getIdSelection());
            if (entretien.getIdAuteur() != null) {
                ps.setString(5, entretien.getIdAuteur());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            if (entretien.getMotif() != null) {
                ps.setString(6, entretien.getMotif());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }

            ps.executeUpdate();
            return entretien;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC sauvegarder Entretien", e);
        }
    }

    @Override
    public Optional<Entretien> trouverParId(String idEntretien) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {

            ps.setString(1, idEntretien);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(RecrutementRowMappers.ENTRETIEN.map(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParId Entretien", e);
        }
    }

    @Override
    public List<Entretien> trouverParSelection(String idSelection) {
        List<Entretien> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_SELECTION)) {

            ps.setString(1, idSelection);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(RecrutementRowMappers.ENTRETIEN.map(rs));
                }
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParSelection Entretien", e);
        }
    }

    @Override
    public List<Entretien> trouverTous() {
        List<Entretien> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultats.add(RecrutementRowMappers.ENTRETIEN.map(rs));
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverTous Entretien", e);
        }
    }

    @Override
    public String prochainId() {
        return "ENT-" + UUID.randomUUID().toString().substring(0, 8);
    }
}


