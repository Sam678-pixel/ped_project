package fonea.ped.infrastructure.persistence.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fonea.ped.domain.Offres.OffreImage;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.OffreRowMappers;
import fonea.ped.useCase.useCaseOffres.ports.OffreImageRepository;

/** Implémentation JDBC de la galerie d'images d'une offre (RG-12). */
public class JdbcOffreImageRepository implements OffreImageRepository {

    private static final String SQL_SAVE = """
        INSERT INTO offre_image (idImage, chemin, dateAjout, ordre, idOffre)
        VALUES (?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            chemin = VALUES(chemin),
            dateAjout = VALUES(dateAjout),
            ordre = VALUES(ordre),
            idOffre = VALUES(idOffre)
        """;

    private static final String SQL_FIND_ID =
        "SELECT * FROM offre_image WHERE idImage = ?";

    private static final String SQL_FIND_OFFRE =
        "SELECT * FROM offre_image WHERE idOffre = ? ORDER BY ordre ASC";

    private static final String SQL_COUNT_OFFRE =
        "SELECT COUNT(*) FROM offre_image WHERE idOffre = ?";

    private static final String SQL_UPDATE_ORDRE =
        "UPDATE offre_image SET ordre = ? WHERE idImage = ?";

    private static final String SQL_DELETE =
        "DELETE FROM offre_image WHERE idImage = ?";

    private static final String SQL_DELETE_OFFRE =
        "DELETE FROM offre_image WHERE idOffre = ?";

    @Override
    public OffreImage sauvegarder(OffreImage image) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_SAVE)) {
            ps.setString(1, image.getIdImage());
            ps.setString(2, image.getChemin());
            if (image.getDateAjout() != null) {
                ps.setTimestamp(3, Timestamp.valueOf(image.getDateAjout()));
            } else {
                ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            }
            ps.setInt(4, image.getOrdre());
            ps.setString(5, image.getIdOffre());
            ps.executeUpdate();
            return image;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC sauvegarder OffreImage", e);
        }
    }

    @Override
    public Optional<OffreImage> trouverParId(String idImage) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ID)) {
            ps.setString(1, idImage);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(OffreRowMappers.OFFRE_IMAGE.map(rs))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParId OffreImage", e);
        }
    }

    @Override
    public List<OffreImage> trouverParOffre(String idOffre) {
        List<OffreImage> resultats = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_OFFRE)) {
            ps.setString(1, idOffre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(OffreRowMappers.OFFRE_IMAGE.map(rs));
            }
            return resultats;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParOffre OffreImage", e);
        }
    }

    @Override
    public int compterParOffre(String idOffre) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_COUNT_OFFRE)) {
            ps.setString(1, idOffre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC compterParOffre OffreImage", e);
        }
    }

    @Override
    public void mettreAJourOrdre(String idImage, int ordre) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE_ORDRE)) {
            ps.setInt(1, ordre);
            ps.setString(2, idImage);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC mettreAJourOrdre OffreImage", e);
        }
    }

    @Override
    public void supprimer(String idImage) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setString(1, idImage);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC supprimer OffreImage", e);
        }
    }

    @Override
    public void supprimerParOffre(String idOffre) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE_OFFRE)) {
            ps.setString(1, idOffre);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC supprimerParOffre OffreImage", e);
        }
    }

    @Override
    public String prochainId() {
        return "IMG-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
