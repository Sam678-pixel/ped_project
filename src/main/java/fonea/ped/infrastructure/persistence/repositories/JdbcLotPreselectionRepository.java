package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.domain.recrutement.StatutLot;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implémentation JDBC des lots de présélection (RG-31 à RG-34).
 * La table {@code ligne_lot} porte les candidatures de chaque lot.
 */
public class JdbcLotPreselectionRepository implements LotPreselectionRepository {

    private static final String SQL_SAVE_LOT = """
        INSERT INTO lot_preselection (idLot, idOffre, idAgent, quota, statut, dateValidation)
        VALUES (?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            idOffre = VALUES(idOffre),
            idAgent = VALUES(idAgent),
            quota = VALUES(quota),
            statut = VALUES(statut),
            dateValidation = VALUES(dateValidation)
        """;

    private static final String SQL_FIND_ID =
        "SELECT * FROM lot_preselection WHERE idLot = ?";

    private static final String SQL_FIND_ALL =
        "SELECT * FROM lot_preselection ORDER BY idLot";

    private static final String SQL_FIND_BY_OFFRE =
        "SELECT * FROM lot_preselection WHERE idOffre = ? ORDER BY idLot";

    private static final String SQL_FIND_BY_AGENT =
        "SELECT * FROM lot_preselection WHERE idAgent = ? ORDER BY idLot";

    private static final String SQL_FIND_BY_CANDIDATURE = """
        SELECT l.* FROM lot_preselection l
        JOIN ligne_lot g ON g.idLot = l.idLot
        WHERE g.idCandidature = ?
        """;

    private static final String SQL_FIND_LIGNES =
        "SELECT idCandidature FROM ligne_lot WHERE idLot = ? ORDER BY idCandidature";

    private static final String SQL_DELETE_LIGNES =
        "DELETE FROM ligne_lot WHERE idLot = ?";

    private static final String SQL_INSERT_LIGNE =
        "INSERT INTO ligne_lot (idLot, idCandidature) VALUES (?, ?)";

    private static final String SQL_DELETE_LIGNES_PAR_OFFRE = """
        DELETE FROM ligne_lot WHERE idLot IN
            (SELECT idLot FROM lot_preselection WHERE idOffre = ?)
        """;

    private static final String SQL_DELETE_LOTS_PAR_OFFRE =
        "DELETE FROM lot_preselection WHERE idOffre = ?";

    @Override
    public LotPreselection sauvegarder(LotPreselection lot) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE_LOT)) {
                ps.setString(1, lot.getIdLot());
                ps.setString(2, lot.getIdOffre());
                ps.setString(3, lot.getIdAgent());
                ps.setInt(4, lot.getQuota());
                ps.setString(5, lot.getStatut().name());
                if (lot.getDateValidation() != null) {
                    ps.setDate(6, Date.valueOf(lot.getDateValidation()));
                } else {
                    ps.setNull(6, Types.DATE);
                }
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_LIGNES)) {
                ps.setString(1, lot.getIdLot());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_LIGNE)) {
                for (String idCandidature : lot.getIdCandidatures()) {
                    ps.setString(1, lot.getIdLot());
                    ps.setString(2, idCandidature);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return lot;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC sauvegarder LotPreselection", e);
        }
    }

    @Override
    public Optional<LotPreselection> trouverParId(String idLot) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {

            ps.setString(1, idLot);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParId LotPreselection", e);
        }
    }

    @Override
    public List<LotPreselection> trouverToutes() {
        return trouverListe(SQL_FIND_ALL, null);
    }

    @Override
    public List<LotPreselection> trouverParOffre(String idOffre) {
        return trouverListe(SQL_FIND_BY_OFFRE, idOffre);
    }

    @Override
    public List<LotPreselection> trouverParAgent(String idAgent) {
        return trouverListe(SQL_FIND_BY_AGENT, idAgent);
    }

    @Override
    public Optional<LotPreselection> trouverParCandidature(String idCandidature) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CANDIDATURE)) {

            ps.setString(1, idCandidature);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur JDBC trouverParCandidature LotPreselection", e);
        }
    }

    @Override
    public void supprimerParOffre(String idOffre) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_LIGNES_PAR_OFFRE)) {
                ps.setString(1, idOffre);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_LOTS_PAR_OFFRE)) {
                ps.setString(1, idOffre);
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC supprimerParOffre LotPreselection", e);
        }
    }

    @Override
    public String prochainId() {
        return "LOT-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private List<LotPreselection> trouverListe(String sql, String param) {
        List<LotPreselection> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(mapper(rs));
                }
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouver LotsPreselection", e);
        }
    }

    private LotPreselection mapper(ResultSet rs) throws SQLException {
        String statut = rs.getString("statut");
        LocalDate dateValidation = rs.getDate("dateValidation") != null
                ? rs.getDate("dateValidation").toLocalDate() : null;
        String idLot = rs.getString("idLot");

        return new LotPreselection(
                idLot,
                rs.getString("idOffre"),
                rs.getString("idAgent"),
                rs.getInt("quota"),
                statut != null ? StatutLot.valueOf(statut) : null,
                dateValidation,
                lignesDe(idLot));
    }

    private List<String> lignesDe(String idLot) throws SQLException {
        List<String> ids = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_LIGNES)) {

            ps.setString(1, idLot);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getString("idCandidature"));
                }
            }
        }
        return ids;
    }
}
