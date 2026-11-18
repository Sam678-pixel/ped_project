package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.MiseEnStageRowMappers;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;

import java.sql.*;
import java.sql.Date;
import java.util.*;

public class JdbcMiseEnStageRepository implements MiseEnStageRepository {

    private static final String SQL_SAVE = """
        INSERT INTO MiseEnStage (idMiseStage, dateDebut, dateFin, StatutStage, idSelection, idEntreprise,
            idAuteurAnnulation, dateAnnulation, motifAnnulation, sansInsertion)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            dateDebut = VALUES(dateDebut),
            dateFin = VALUES(dateFin),
            StatutStage = VALUES(StatutStage),
            idSelection = VALUES(idSelection),
            idEntreprise = VALUES(idEntreprise),
            idAuteurAnnulation = VALUES(idAuteurAnnulation),
            dateAnnulation = VALUES(dateAnnulation),
            motifAnnulation = VALUES(motifAnnulation),
            sansInsertion = VALUES(sansInsertion)
        """;
    private static final String SQL_FIND_ID = "SELECT * FROM MiseEnStage WHERE idMiseStage = ?";
    private static final String SQL_FIND_ALL = "SELECT * FROM MiseEnStage ORDER BY dateDebut DESC";
    private static final String SQL_FIND_SEL = "SELECT * FROM MiseEnStage WHERE idSelection = ?";
    private static final String SQL_FIND_ENT = "SELECT * FROM MiseEnStage WHERE idEntreprise = ?";
    private static final String SQL_FIND_DIPLOME = """
        SELECT m.* FROM MiseEnStage m
        JOIN Selection s ON s.idSelection = m.idSelection
        JOIN Preselection p ON p.idPreselection = s.idPreselection
        JOIN Candidature c ON c.idCandidature = p.idCandidature
        WHERE c.`idDiplomé` = ?
        ORDER BY m.dateDebut DESC
        """;
    private static final String SQL_FIND_ACTIF_DIPLOME = """
        SELECT m.* FROM MiseEnStage m
        JOIN Selection s ON s.idSelection = m.idSelection
        JOIN Preselection p ON p.idPreselection = s.idPreselection
        JOIN Candidature c ON c.idCandidature = p.idCandidature
        WHERE c.`idDiplomé` = ? AND m.StatutStage = 'EN_COURS'
        LIMIT 1
        """;
    private static final String SQL_EXISTS_SEL = "SELECT 1 FROM MiseEnStage WHERE idSelection = ?";
    private static final String SQL_EXISTS = "SELECT 1 FROM MiseEnStage WHERE idMiseStage = ?";
    private static final String SQL_COUNT_EN_COURS =
        "SELECT COUNT(*) FROM MiseEnStage WHERE StatutStage = 'EN_COURS'";
    private static final String SQL_DELETE = "DELETE FROM MiseEnStage WHERE idMiseStage = ?";

    @Override public MiseEnStage sauvegarder(MiseEnStage m) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, m.getIdMiseStage());
            if (m.getDateDebut() != null) ps.setDate(2, Date.valueOf(m.getDateDebut())); else ps.setNull(2, Types.DATE);
            if (m.getDateFin() != null) ps.setDate(3, Date.valueOf(m.getDateFin())); else ps.setNull(3, Types.DATE);
            ps.setString(4, m.getStatutStage().name());
            ps.setString(5, m.getIdSelection());
            ps.setString(6, m.getIdEntreprise());
            ps.setString(7, m.getIdAuteurAnnulation());
            if (m.getDateAnnulation() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(m.getDateAnnulation()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            ps.setString(9, m.getMotifAnnulation());
            ps.setBoolean(10, m.isSansInsertion());
            ps.executeUpdate();
            return m;
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage save", e); }
    }

    @Override public Optional<MiseEnStage> trouverParId(String id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(MiseEnStageRowMappers.MISE_EN_STAGE.map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage find", e); }
    }

    @Override public List<MiseEnStage> trouverToutes() {
        List<MiseEnStage> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(MiseEnStageRowMappers.MISE_EN_STAGE.map(rs));
            return list;
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage findAll", e); }
    }

    @Override public long compterStagesEnCours() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_EN_COURS);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage countEnCours", e); }
    }

    @Override public Optional<MiseEnStage> trouverParSelection(String idSelection) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_SEL)) {
            ps.setString(1, idSelection);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(MiseEnStageRowMappers.MISE_EN_STAGE.map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage findBySel", e); }
    }

    @Override public List<MiseEnStage> trouverParEntreprise(String idEntreprise) {
        List<MiseEnStage> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ENT)) {
            ps.setString(1, idEntreprise);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(MiseEnStageRowMappers.MISE_EN_STAGE.map(rs));
            }
            return list;
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage findByEnt", e); }
    }

    @Override public List<MiseEnStage> trouverParDiplome(String idDiplome) {
        List<MiseEnStage> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_DIPLOME)) {
            ps.setString(1, idDiplome);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(MiseEnStageRowMappers.MISE_EN_STAGE.map(rs));
            }
            return list;
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage findByDiplome", e); }
    }

    @Override public Optional<MiseEnStage> trouverStageActifParDiplome(String idDiplome) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ACTIF_DIPLOME)) {
            ps.setString(1, idDiplome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(MiseEnStageRowMappers.MISE_EN_STAGE.map(rs))
                        : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage findActifByDiplome", e); }
    }

    @Override public boolean existeParId(String id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage exists", e); }
    }

    @Override public boolean existeParSelection(String idSelection) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_SEL)) {
            ps.setString(1, idSelection);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage existsBySel", e); }
    }

    @Override public void supprimer(String id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("JDBC MiseEnStage delete", e); }
    }

    @Override public String prochainId() {
        return "MES-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
