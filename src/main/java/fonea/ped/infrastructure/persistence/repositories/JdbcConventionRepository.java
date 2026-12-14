package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.ResiliationMotif;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.ConventionRowMappers;
import fonea.ped.usecase.convention.ConventionRepository;

import java.sql.*;
import java.sql.Date;
import java.util.*;

public class JdbcConventionRepository implements ConventionRepository {

    private final JdbcResiliationRepository resiliations = new JdbcResiliationRepository();
    private final JdbcResiliationMotifRepository resiliationMotifs = new JdbcResiliationMotifRepository();

    private static final String SQL_SAVE = """
        INSERT INTO Convention (idConvention, dateEffet, tauxFonea, tauxEntreprise, StatutConvention, TypeConvention, idEntreprise, cheminPdf, hashPdf)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            dateEffet = VALUES(dateEffet),
            tauxFonea = VALUES(tauxFonea),
            tauxEntreprise = VALUES(tauxEntreprise),
            StatutConvention = VALUES(StatutConvention),
            TypeConvention = VALUES(TypeConvention),
            idEntreprise = VALUES(idEntreprise),
            cheminPdf = VALUES(cheminPdf),
            hashPdf = VALUES(hashPdf)
        """;
    private static final String SQL_FIND_ID =
        "SELECT * FROM Convention WHERE idConvention = ?";
    private static final String SQL_FIND_ALL =
        "SELECT * FROM Convention ORDER BY dateEffet DESC";
    private static final String SQL_FIND_BY_ENTREPRISE =
        "SELECT * FROM Convention WHERE idEntreprise = ? ORDER BY dateEffet DESC";
    private static final String SQL_FIND_ACTIVES =
        "SELECT * FROM Convention WHERE StatutConvention = 'ACTIVE'";
    private static final String SQL_EXISTS =
        "SELECT 1 FROM Convention WHERE idConvention = ?";
    private static final String SQL_DELETE =
        "DELETE FROM Convention WHERE idConvention = ?";

    @Override
    public Convention sauvegarder(Convention c) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, c.getIdConvention());
            if (c.getDateEffet() != null) ps.setDate(2, Date.valueOf(c.getDateEffet()));
            else ps.setNull(2, Types.DATE);
            if (c.getTauxFonea() != null) ps.setDouble(3, c.getTauxFonea());
            else ps.setNull(3, Types.DECIMAL);
            if (c.getTauxEntreprise() != null) ps.setDouble(4, c.getTauxEntreprise());
            else ps.setNull(4, Types.DECIMAL);
            ps.setString(5, c.getStatutConvention()!=null ? c.getStatutConvention().name():null);
            ps.setString(6, c.getTypeConvention().getIdTypeConvention());
            ps.setString(7, c.getIdEntreprise());
            ps.setString(8, c.getCheminPdf());
            ps.setString(9, c.getHashPdf());
            ps.executeUpdate();
            return c;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC sauvegarder Convention", e);
        }
    }

    @Override
    public Optional<Convention> trouverParId(String id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(ConventionRowMappers.CONVENTION.map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParId Convention", e);
        }
    }

    @Override
    public List<Convention> trouverToutes() {
        List<Convention> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(ConventionRowMappers.CONVENTION.map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverToutes Convention", e);
        }
    }

    @Override
    public List<Convention> trouverParEntreprise(String idEntreprise) {
        List<Convention> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ENTREPRISE)) {
            ps.setString(1, idEntreprise);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(ConventionRowMappers.CONVENTION.map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParEntreprise Convention", e);
        }
    }

    @Override
    public List<Convention> trouverActives() {
        List<Convention> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ACTIVES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(ConventionRowMappers.CONVENTION.map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverActives Convention", e);
        }
    }

    @Override
    public boolean existeParId(String id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC existeParId Convention", e);
        }
    }

    @Override
    public void supprimer(String id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC supprimer Convention", e);
        }
    }

    @Override
    public String prochainId() {
        return "CNV-" + UUID.randomUUID().toString().substring(0, 8);
    }

    // ==================== Resiliation ====================

    @Override public Resiliation sauvegarder(Resiliation r) { return resiliations.sauvegarder(r); }
    @Override public Optional<Resiliation> trouverResiliationParId(String id) {
        return resiliations.trouverParId(id);
    }
    @Override public List<Resiliation> trouverResiliationsParConvention(String id) {
        return resiliations.trouverParConvention(id);
    }
    @Override public List<Resiliation> trouverToutesResiliations() { return resiliations.trouverToutes(); }
    @Override public boolean existeResiliationParId(String id) { return resiliations.existeParId(id); }
    @Override public void supprimerResiliation(String id) { resiliations.supprimer(id); }
    @Override public String prochainIdResiliation() { return resiliations.prochainId(); }

    // ==================== ResiliationMotif ====================

    @Override public ResiliationMotif sauvegarder(ResiliationMotif l) {
        return resiliationMotifs.sauvegarder(l);
    }
    @Override public List<ResiliationMotif> trouverMotifsParResiliation(String id) {
        return resiliationMotifs.trouverParResiliation(id);
    }
    @Override public List<ResiliationMotif> trouverResiliationsParMotif(String id) {
        return resiliationMotifs.trouverParMotif(id);
    }
    @Override public boolean existeResiliationMotif(String idResiliation, String idMotif) {
        return resiliationMotifs.existe(idResiliation, idMotif);
    }
    @Override public void supprimerResiliationMotif(String idResiliation, String idMotif) {
        resiliationMotifs.supprimer(idResiliation, idMotif);
    }
}


