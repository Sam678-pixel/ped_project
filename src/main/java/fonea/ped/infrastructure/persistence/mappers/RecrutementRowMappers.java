package fonea.ped.infrastructure.persistence.mappers;

import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Document;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.PhaseCandidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.recrutement.StatutEntretien;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Mappers JDBC des objets du recrutement.
 *
 * <p>La table {@code Candidature} ne contient aucune colonne {@code Documents} :
 * les pièces jointes sont portées par la table de liaison
 * {@code piece_a_joindre} et chargées séparément par
 * {@code JdbcCandidatureRepository}. Le mapper se limite donc aux colonnes
 * réellement présentes et renvoie une liste de documents vide, que le
 * repository enrichit ensuite.</p>
 */
public class RecrutementRowMappers {

    public static final RowMapper<Document> DOCUMENT = rs ->
        new Document(
                rs.getString("idDocument"),
                rs.getString("cheminFichier"),
                rs.getString("idDiplomé"),
                rs.getString("idTypedocument")
        );

    public static final RowMapper<Candidature> CANDIDATURE = rs -> {
        String statut = rs.getString("StatutCandidature");
        String phase = rs.getString("phaseAnnulation");

        return new Candidature(
                rs.getString("idCandidature"),
                rs.getObject("dateDepot", LocalDate.class),
                statut != null ? StatutCandidature.valueOf(statut) : null,
                rs.getString("idDiplomé"),
                rs.getString("idPublication"),
                List.of(),
                rs.getString("idAuteurAnnulation"),
                dateTime(rs, "dateAnnulation"),
                rs.getString("motifAnnulation"),
                phase != null && !phase.isBlank() ? PhaseCandidature.valueOf(phase) : null,
                rs.getString("idAuteurRejet"),
                dateTime(rs, "dateRejet"),
                rs.getString("motifRejet")
        );
    };

    public static final RowMapper<Preselection> PRESELECTION = rs -> {
        String statut = rs.getString("StatutPreselection");

        return new Preselection(
                rs.getString("idPreselection"),
                rs.getObject("datePreselection", LocalDate.class),
                statut != null ? StatutCandidature.valueOf(statut) : null,
                rs.getString("idAgent"),
                rs.getString("idCandidature"),
                rs.getString("idLot"),
                rs.getObject("dateValidation", LocalDate.class),
                rs.getObject("dateFinValidite", LocalDate.class)
        );
    };

    public static final RowMapper<Selection> SELECTION = rs -> {
        String statut = rs.getString("StatutSelection");

        return new Selection(
                rs.getString("idSelection"),
                rs.getObject("dateSelection", LocalDate.class),
                statut != null ? StatutCandidature.valueOf(statut) : null,
                rs.getString("idPreselection"),
                rs.getString("idAuteurAnnulation"),
                dateTime(rs, "dateAnnulation"),
                rs.getString("motifAnnulation")
        );
    };

    public static final RowMapper<Entretien> ENTRETIEN = rs -> {
        String statut = rs.getString("statut");

        return new Entretien(
                rs.getString("idEntretien"),
                dateTime(rs, "dateHeure"),
                statut != null ? StatutEntretien.valueOf(statut) : null,
                rs.getString("idSelection"),
                rs.getString("idAuteur"),
                rs.getString("motif")
        );
    };

    private static LocalDateTime dateTime(ResultSet rs, String colonne) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(colonne);
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}

