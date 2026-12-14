package fonea.ped.infrastructure.persistence.repositories;

import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.diplome.DiplomeCompetence;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.DiplomeRowMappers;
import fonea.ped.infrastructure.persistence.mappers.LiaisonRowMappers;
import fonea.ped.usecase.diplome.DiplomeRepository;

import java.sql.*;
import java.util.*;

public class JdbcDiplomeRepository implements DiplomeRepository {

    private static final String SQL_SAVE = """
        INSERT INTO `Diplomé` (`idDiplomé`, nom, prenom, dateNaissance, sexe,
                               niveauDiplome, `annéeOptention`, Filiere, idUtilisateur)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE nom = VALUES(nom), prenom = VALUES(prenom),
                                dateNaissance = VALUES(dateNaissance), sexe = VALUES(sexe),
                                niveauDiplome = VALUES(niveauDiplome),
                                `annéeOptention` = VALUES(`annéeOptention`),
                                Filiere = VALUES(Filiere), idUtilisateur = VALUES(idUtilisateur)
        """;
    private static final String SQL_FIND_ID = "SELECT * FROM `Diplomé` WHERE `idDiplomé` = ?";
    private static final String SQL_FIND_ALL = "SELECT * FROM `Diplomé` ORDER BY nom";
    private static final String SQL_EXISTS = "SELECT 1 FROM `Diplomé` WHERE `idDiplomé` = ?";

    private static final String SQL_SAVE_COMPETENCE =
        "INSERT IGNORE INTO possede (`idDiplomé`, idCompetence) VALUES (?, ?)";
    private static final String SQL_FIND_COMPETENCES_DIP =
        "SELECT * FROM possede WHERE `idDiplomé` = ?";
    private static final String SQL_FIND_COMPETENCES_COMP =
        "SELECT * FROM possede WHERE idCompetence = ?";
    private static final String SQL_EXISTS_COMPETENCE =
        "SELECT 1 FROM possede WHERE `idDiplomé` = ? AND idCompetence = ?";
    private static final String SQL_DELETE_COMPETENCE =
        "DELETE FROM possede WHERE `idDiplomé` = ? AND idCompetence = ?";

    @Override
    public Diplome sauvegarder(Diplome d) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_SAVE)) {
            ps.setString(1, d.getIdDiplome());
            ps.setString(2, d.getNom());
            ps.setString(3, d.getPrenom());
            if (d.getDateNaissance() != null)
                ps.setDate(4, java.sql.Date.valueOf(d.getDateNaissance()));
            else ps.setNull(4, Types.DATE);
            ps.setString(5, d.getSexe());
            ps.setString(6, d.getNiveauDiplome());
            ps.setString(7, d.getAnneeObtention());
            ps.setString(8, d.getFiliere());
            ps.setString(9, d.getIdUtilisateur());
            ps.executeUpdate();
            return d;
        } catch (SQLException e) { throw new RuntimeException("JDBC Diplome save", e); }
    }

    @Override
    public Optional<Diplome> trouverParId(String id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(DiplomeRowMappers.DIPLOME.map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException("JDBC Diplome find", e); }
    }

    @Override
    public List<Diplome> trouverTous() {
        List<Diplome> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(DiplomeRowMappers.DIPLOME.map(rs));
            return list;
        } catch (SQLException e) { throw new RuntimeException("JDBC Diplome findAll", e); }
    }

    @Override
    public boolean existeParId(String id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_EXISTS)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new RuntimeException("JDBC Diplome exists", e); }
    }

    @Override
    public String prochainId() {
        return "DPL-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Override
    public DiplomeCompetence sauvegarder(DiplomeCompetence l) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_SAVE_COMPETENCE)) {
            ps.setString(1, l.getIdDiplome());
            ps.setString(2, l.getIdCompetence());
            ps.executeUpdate();
            return l;
        } catch (SQLException e) { throw new RuntimeException("JDBC DiplomeCompetence save", e); }
    }

    @Override
    public List<DiplomeCompetence> trouverParDiplome(String id) {
        return trouverCompetences(SQL_FIND_COMPETENCES_DIP, id);
    }

    @Override
    public List<DiplomeCompetence> trouverParCompetence(String id) {
        return trouverCompetences(SQL_FIND_COMPETENCES_COMP, id);
    }

    private List<DiplomeCompetence> trouverCompetences(String sql, String parametre) {
        List<DiplomeCompetence> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, parametre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(LiaisonRowMappers.DIPLOME_COMPETENCE.map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("JDBC DiplomeCompetence find", e);
        }
    }

    @Override
    public boolean existe(String idDiplome, String idCompetence) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_EXISTS_COMPETENCE)) {
            ps.setString(1, idDiplome);
            ps.setString(2, idCompetence);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            throw new RuntimeException("JDBC DiplomeCompetence exists", e);
        }
    }

    @Override
    public void supprimer(String idDiplome, String idCompetence) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE_COMPETENCE)) {
            ps.setString(1, idDiplome);
            ps.setString(2, idCompetence);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("JDBC DiplomeCompetence delete", e);
        }
    }
}


