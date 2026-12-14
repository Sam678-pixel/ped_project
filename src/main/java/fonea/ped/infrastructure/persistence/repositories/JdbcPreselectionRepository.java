package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.entity.Offres.PreselectionCritere;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.RecrutementRowMappers;
import fonea.ped.usecase.preselection.PreselectionRepository;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/**
 * Implémentation JDBC du port PreselectionRepository.
 * SQL MySQL uniquement.
 */
public class JdbcPreselectionRepository implements PreselectionRepository {

    private final JdbcLotPreselectionRepository lots = new JdbcLotPreselectionRepository();
    private final JdbcPreselectionCritereRepository criteres = new JdbcPreselectionCritereRepository();

    // ============ SQL ============

    private static final String SQL_SAVE = """
        INSERT INTO Preselection (idPreselection, datePreselection, StatutPreselection,
            idAgent, idCandidature, idLot, dateValidation, dateFinValidite)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            datePreselection = VALUES(datePreselection),
            StatutPreselection = VALUES(StatutPreselection),
            idAgent = VALUES(idAgent),
            idCandidature = VALUES(idCandidature),
            idLot = VALUES(idLot),
            dateValidation = VALUES(dateValidation),
            dateFinValidite = VALUES(dateFinValidite)
        """;

    private static final String SQL_FIND_ID =
        "SELECT * FROM Preselection WHERE idPreselection = ?";

    private static final String SQL_FIND_ALL =
        "SELECT * FROM Preselection ORDER BY datePreselection DESC";

    private static final String SQL_FIND_BY_CANDIDATURE =
        "SELECT * FROM Preselection WHERE idCandidature = ?";

    private static final String SQL_FIND_BY_AGENT =
        "SELECT * FROM Preselection WHERE idAgent = ?";

    private static final String SQL_FIND_BY_OFFRE = """
        SELECT p.* FROM Preselection p
        JOIN Candidature c ON c.idCandidature = p.idCandidature
        JOIN Publication pub ON pub.idPublication = c.idPublication
        WHERE pub.idOffre = ?
        ORDER BY p.idPreselection
        """;

    private static final String SQL_FIND_PERIMEES = """
        SELECT * FROM Preselection
        WHERE dateValidation IS NOT NULL
          AND dateFinValidite IS NOT NULL
          AND dateFinValidite <= ?
          AND StatutPreselection = 'PRESELECTIONNEE'
        """;

    private static final String SQL_EXISTS_CAND =
        "SELECT 1 FROM Preselection WHERE idCandidature = ?";

    private static final String SQL_EXISTS =
        "SELECT 1 FROM Preselection WHERE idPreselection = ?";

    private static final String SQL_DELETE =
        "DELETE FROM Preselection WHERE idPreselection = ?";

    // ============ MÉTHODES DU PORT ============

    @Override
    public Preselection sauvegarder(Preselection preselection) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {

            ps.setString(1, preselection.getIdPreselection());

            if (preselection.getDatePreselection() != null) {
                ps.setDate(2, Date.valueOf(preselection.getDatePreselection()));
            } else {
                ps.setNull(2, Types.DATE);
            }

            ps.setString(3, preselection.getStatutPreselection().name());
            ps.setString(4, preselection.getIdAgent());
            ps.setString(5, preselection.getIdCandidature());
            ps.setString(6, preselection.getIdLot());
            if (preselection.getDateValidation() != null) {
                ps.setDate(7, Date.valueOf(preselection.getDateValidation()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            if (preselection.getDateFinValidite() != null) {
                ps.setDate(8, Date.valueOf(preselection.getDateFinValidite()));
            } else {
                ps.setNull(8, Types.DATE);
            }

            ps.executeUpdate();
            return preselection;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC sauvegarder Preselection", e);
        }
    }

    @Override
    public Optional<Preselection> trouverParId(String idPreselection) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {

            ps.setString(1, idPreselection);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(RecrutementRowMappers.PRESELECTION.map(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParId Preselection", e);
        }
    }

    @Override
    public List<Preselection> trouverToutes() {
        List<Preselection> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultats.add(RecrutementRowMappers.PRESELECTION.map(rs));
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverToutes Preselection", e);
        }
    }

    @Override
    public List<Preselection> trouverParCandidature(String idCandidature) {
        return trouverListe(SQL_FIND_BY_CANDIDATURE, idCandidature);
    }

    @Override
    public List<Preselection> trouverParAgent(String idAgent) {
        return trouverListe(SQL_FIND_BY_AGENT, idAgent);
    }

    @Override
    public List<Preselection> trouverParOffre(String idOffre) {
        return trouverListe(SQL_FIND_BY_OFFRE, idOffre);
    }

    @Override
    public List<Preselection> trouverPerimees(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("La date de référence est obligatoire.");
        }
        List<Preselection> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_PERIMEES)) {

            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(RecrutementRowMappers.PRESELECTION.map(rs));
                }
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverPerimees Preselection", e);
        }
    }

    private List<Preselection> trouverListe(String sql, String param) {
        List<Preselection> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(RecrutementRowMappers.PRESELECTION.map(rs));
                }
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC find Preselection", e);
        }
    }

    @Override
    public boolean existeParCandidature(String idCandidature) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_CAND)) {

            ps.setString(1, idCandidature);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC existeParCandidature Preselection", e);
        }
    }

    @Override
    public boolean existeParId(String idPreselection) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS)) {

            ps.setString(1, idPreselection);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC existeParId Preselection", e);
        }
    }

    @Override
    public void supprimer(String idPreselection) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setString(1, idPreselection);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC supprimer Preselection", e);
        }
    }

    @Override
    public String prochainId() {
        return "PRE-" + UUID.randomUUID().toString().substring(0, 8);
    }

    // ==================== LotPreselection ====================

    @Override public LotPreselection sauvegarder(LotPreselection l) { return lots.sauvegarder(l); }
    @Override public Optional<LotPreselection> trouverLotParId(String id) { return lots.trouverParId(id); }
    @Override public List<LotPreselection> trouverTousLots() { return lots.trouverToutes(); }
    @Override public List<LotPreselection> trouverLotsParOffre(String id) { return lots.trouverParOffre(id); }
    @Override public List<LotPreselection> trouverLotsParAgent(String id) { return lots.trouverParAgent(id); }
    @Override public Optional<LotPreselection> trouverLotParCandidature(String id) {
        return lots.trouverParCandidature(id);
    }
    @Override public void supprimerLotsParOffre(String id) { lots.supprimerParOffre(id); }
    @Override public String prochainIdLot() { return lots.prochainId(); }

    // ==================== PreselectionCritere ====================

    @Override public PreselectionCritere sauvegarder(PreselectionCritere l) { return criteres.sauvegarder(l); }
    @Override public List<PreselectionCritere> trouverCriteresParPreselection(String id) {
        return criteres.trouverParPreselection(id);
    }
    @Override public List<PreselectionCritere> trouverLiaisonsParCritere(String id) {
        return criteres.trouverParCritere(id);
    }
    @Override public boolean existeLiaisonCritere(String idPreselection, String idCritere) {
        return criteres.existe(idPreselection, idCritere);
    }
    @Override public void supprimerLiaisonCritere(String idPreselection, String idCritere) {
        criteres.supprimer(idPreselection, idCritere);
    }
}


