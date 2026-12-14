package fonea.ped.infrastructure.persistence.repositories;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import fonea.ped.entity.Offres.OffreCompetence;
import fonea.ped.entity.Offres.OffreCritere;
import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffrePrerequis;
import fonea.ped.entity.Offres.OffreQualification;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.infrastructure.persistence.config.DatabaseConnection;
import fonea.ped.infrastructure.persistence.mappers.OffreRowMappers;
import fonea.ped.usecase.offres.OffreRepository;

/**
 * Implémentation JDBC du port OffreRepository.
 * Format : repository + SQL regroupés, mapper séparé (OffreRowMappers).
 * SQL compatible MySQL uniquement.
 */
public class JdbcOffreRepository implements OffreRepository {

    private final JdbcOffreImageRepository images = new JdbcOffreImageRepository();
    private final JdbcOffreCompetenceRepository competences = new JdbcOffreCompetenceRepository();
    private final JdbcOffreCritereRepository criteres = new JdbcOffreCritereRepository();
    private final JdbcOffrePrerequisRepository prerequis = new JdbcOffrePrerequisRepository();
    private final JdbcOffreQualificationRepository qualifications = new JdbcOffreQualificationRepository();

    // ============ SQL ============

    private static final String COLONNES = """
        idOffre, intitule, description, villeStage, dureeMois, StatutOffre, nbrePlaces,
        idPoste, idDomain, idConvention, dateCloture, version,
        idCreateur, idDernierModificateur, idValidateur,
        dateCreation, dateSoumission, dateValidation, dateDerniereModification, dejaPubliee
        """;

    private static final String SQL_SAVE = """
        INSERT INTO OffresStage (""" + COLONNES + """
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            intitule = VALUES(intitule),
            description = VALUES(description),
            villeStage = VALUES(villeStage),
            dureeMois = VALUES(dureeMois),
            StatutOffre = VALUES(StatutOffre),
            nbrePlaces = VALUES(nbrePlaces),
            idPoste = VALUES(idPoste),
            idDomain = VALUES(idDomain),
            idConvention = VALUES(idConvention),
            dateCloture = VALUES(dateCloture),
            version = VALUES(version),
            idDernierModificateur = VALUES(idDernierModificateur),
            idValidateur = VALUES(idValidateur),
            dateSoumission = VALUES(dateSoumission),
            dateValidation = VALUES(dateValidation),
            dateDerniereModification = VALUES(dateDerniereModification),
            dejaPubliee = VALUES(dejaPubliee)
        """;

    private static final String SQL_UPDATE = """
        UPDATE OffresStage SET
            intitule = ?, description = ?, villeStage = ?, dureeMois = ?,
            StatutOffre = ?, nbrePlaces = ?, idPoste = ?, idDomain = ?, idConvention = ?,
            dateCloture = ?, version = ?,
            idCreateur = ?, idDernierModificateur = ?, idValidateur = ?,
            dateCreation = ?, dateSoumission = ?, dateValidation = ?,
            dateDerniereModification = ?, dejaPubliee = ?
        WHERE idOffre = ? AND version = ?
        """;

    private static final String SQL_FIND_ID =
        "SELECT * FROM OffresStage WHERE idOffre = ?";

    private static final String SQL_FIND_ALL =
        "SELECT * FROM OffresStage ORDER BY intitule";

    private static final String SQL_FIND_BY_CONV =
        "SELECT * FROM OffresStage WHERE idConvention = ? ORDER BY intitule";

    private static final String SQL_FIND_PUBLIEES =
        "SELECT * FROM OffresStage WHERE StatutOffre IN ('PUBLIEE', 'SUSPENDUE')";

    private static final String SQL_FIND_A_CLOTURER = """
        SELECT * FROM OffresStage
        WHERE dateCloture IS NOT NULL AND dateCloture <= ?
          AND StatutOffre IN ('PUBLIEE', 'SUSPENDUE')
        """;

    private static final String SQL_EXISTS =
        "SELECT 1 FROM OffresStage WHERE idOffre = ?";

    private static final String SQL_DELETE =
        "DELETE FROM OffresStage WHERE idOffre = ?";

    // ============ MÉTHODES DU PORT ============

    @Override
    public OffresStages sauvegarder(OffresStages offre) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {

            remplir(ps, offre);
            ps.executeUpdate();
            return offre;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC sauvegarder Offre", e);
        }
    }

    @Override
    public OffresStages mettreAJour(OffresStages offre, int versionAttendue) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            remplirSansId(ps, offre);
            ps.setString(20, offre.getIdOffre());
            ps.setInt(21, versionAttendue);

            int lignes = ps.executeUpdate();
            if (lignes == 0) {
                int actuelle = trouverParId(offre.getIdOffre())
                        .map(OffresStages::getVersion)
                        .orElseThrow(() -> new OffreIntrouvableException(offre.getIdOffre()));
                throw new ConflitVersionException(offre.getIdOffre(), versionAttendue, actuelle);
            }
            return offre;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC mettreAJour Offre", e);
        }
    }

    @Override
    public Optional<OffresStages> trouverParId(String idOffre) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {

            ps.setString(1, idOffre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(OffreRowMappers.OFFRE.map(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverParId Offre", e);
        }
    }

    @Override
    public List<OffresStages> trouverToutes() {
        return trouver(SQL_FIND_ALL, null);
    }

    @Override
    public List<OffresStages> trouverParConvention(String idConvention) {
        return trouver(SQL_FIND_BY_CONV, idConvention);
    }

    @Override
    public List<OffresStages> trouverACloturer(LocalDate date) {
        List<OffresStages> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_A_CLOTURER)) {

            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(OffreRowMappers.OFFRE.map(rs));
                }
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouverACloturer Offre", e);
        }
    }

    @Override
    public List<OffresStages> offrePubliees() {
        return trouver(SQL_FIND_PUBLIEES, null);
    }

    @Override
    public boolean existeParId(String idOffre) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS)) {

            ps.setString(1, idOffre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC existeParId Offre", e);
        }
    }

    @Override
    public void supprimer(String idOffre) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setString(1, idOffre);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC supprimer Offre", e);
        }
    }

    @Override
    public String prochainId() {
        return "OFF-" + UUID.randomUUID().toString().substring(0, 8);
    }

    // ============ AIDES ============

    private List<OffresStages> trouver(String sql, String parametre) {
        List<OffresStages> resultats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (parametre != null) {
                ps.setString(1, parametre);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(OffreRowMappers.OFFRE.map(rs));
                }
            }
            return resultats;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC trouver Offre", e);
        }
    }

    private static void remplir(PreparedStatement ps, OffresStages offre) throws SQLException {
        ps.setString(1, offre.getIdOffre());
        remplirChamps(ps, offre, 2);
    }

    private static void remplirSansId(PreparedStatement ps, OffresStages offre) throws SQLException {
        remplirChamps(ps, offre, 1);
    }

    private static void remplirChamps(PreparedStatement ps, OffresStages offre, int debut)
            throws SQLException {
        int i = debut;
        ps.setString(i++, offre.getIntitule());
        ps.setString(i++, offre.getDescription());
        ps.setString(i++, offre.getVilleStage());
        setEntier(ps, i++, offre.getDureeMois());
        ps.setString(i++, offre.getStatutOffre().name());
        setEntier(ps, i++, offre.getNbrePlaces());
        ps.setString(i++, offre.getIdPoste());
        ps.setString(i++, offre.getIdDomaine());
        ps.setString(i++, offre.getIdConvention());
        setDate(ps, i++, offre.getDateCloture());
        ps.setInt(i++, offre.getVersion());
        ps.setString(i++, offre.getIdCreateur());
        ps.setString(i++, offre.getIdDernierModificateur());
        ps.setString(i++, offre.getIdValidateur());
        setDateHeure(ps, i++, offre.getDateCreation());
        setDateHeure(ps, i++, offre.getDateSoumission());
        setDateHeure(ps, i++, offre.getDateValidation());
        setDateHeure(ps, i++, offre.getDateDerniereModification());
        ps.setBoolean(i, offre.isDejaPubliee());
    }

    private static void setEntier(PreparedStatement ps, int index, Integer valeur)
            throws SQLException {
        if (valeur != null) ps.setInt(index, valeur);
        else ps.setNull(index, Types.INTEGER);
    }

    private static void setDate(PreparedStatement ps, int index, LocalDate valeur)
            throws SQLException {
        if (valeur != null) ps.setDate(index, Date.valueOf(valeur));
        else ps.setNull(index, Types.DATE);
    }

    private static void setDateHeure(PreparedStatement ps, int index, LocalDateTime valeur)
            throws SQLException {
        if (valeur != null) ps.setTimestamp(index, Timestamp.valueOf(valeur));
        else ps.setNull(index, Types.TIMESTAMP);
    }

    // ==================== OffreImage ====================

    @Override public OffreImage sauvegarder(OffreImage image) { return images.sauvegarder(image); }
    @Override public Optional<OffreImage> trouverImageParId(String id) { return images.trouverParId(id); }
    @Override public List<OffreImage> trouverImagesParOffre(String id) { return images.trouverParOffre(id); }
    @Override public int compterImagesParOffre(String id) { return images.compterParOffre(id); }
    @Override public void mettreAJourOrdreImage(String id, int ordre) { images.mettreAJourOrdre(id, ordre); }
    @Override public void supprimerImage(String id) { images.supprimer(id); }
    @Override public void supprimerImagesParOffre(String id) { images.supprimerParOffre(id); }
    @Override public String prochainIdImage() { return images.prochainId(); }

    // ==================== OffreCompetence ====================

    @Override public OffreCompetence sauvegarder(OffreCompetence l) { return competences.sauvegarder(l); }
    @Override public List<OffreCompetence> trouverCompetencesParOffre(String id) {
        return competences.trouverParOffre(id);
    }
    @Override public void supprimerCompetencesParOffre(String id) { competences.supprimerParOffre(id); }
    @Override public String prochainIdCompetence() { return competences.prochainId(); }

    // ==================== OffreCritere ====================

    @Override public OffreCritere sauvegarder(OffreCritere l) { return criteres.sauvegarder(l); }
    @Override public List<OffreCritere> trouverCriteresParOffre(String id) {
        return criteres.trouverParOffre(id);
    }
    @Override public List<OffreCritere> trouverCriteresParCritere(String id) {
        return criteres.trouverParCritere(id);
    }
    @Override public void supprimerCriteresParOffre(String id) { criteres.supprimerParOffre(id); }
    @Override public String prochainIdCritere() { return criteres.prochainId(); }

    // ==================== OffrePrerequis ====================

    @Override public OffrePrerequis sauvegarder(OffrePrerequis l) { return prerequis.sauvegarder(l); }
    @Override public List<OffrePrerequis> trouverPrerequisParOffre(String id) {
        return prerequis.trouverParOffre(id);
    }
    @Override public void supprimerPrerequisParOffre(String id) { prerequis.supprimerParOffre(id); }
    @Override public String prochainIdPrerequis() { return prerequis.prochainId(); }

    // ==================== OffreQualification ====================

    @Override public OffreQualification sauvegarder(OffreQualification l) { return qualifications.sauvegarder(l); }
    @Override public List<OffreQualification> trouverQualificationsParOffre(String id) {
        return qualifications.trouverParOffre(id);
    }
    @Override public void supprimerQualificationsParOffre(String id) {
        qualifications.supprimerParOffre(id);
    }
    @Override public String prochainIdQualification() { return qualifications.prochainId(); }
}


