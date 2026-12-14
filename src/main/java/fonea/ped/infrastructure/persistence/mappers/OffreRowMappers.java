package fonea.ped.infrastructure.persistence.mappers;

import java.sql.Date;
import java.sql.Timestamp;

import fonea.ped.entity.Offres.OffreCompetence;
import fonea.ped.entity.Offres.OffreCritere;
import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffrePrerequis;
import fonea.ped.entity.Offres.OffreQualification;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;

public final class OffreRowMappers {

    private OffreRowMappers() {}

    public static final RowMapper<OffresStages> OFFRE = rs -> {
        Date cloture = rs.getDate("dateCloture");
        return new OffresStages(
                rs.getString("idOffre"),
                rs.getString("intitule"),
                rs.getString("description"),
                rs.getString("villeStage"),
                rs.getObject("dureeMois") != null ? rs.getInt("dureeMois") : null,
                StatutOffre.valueOf(rs.getString("StatutOffre")),
                rs.getObject("nbrePlaces") != null ? rs.getInt("nbrePlaces") : 0,
                rs.getString("idPoste"),
                rs.getString("idDomain"),
                rs.getString("idConvention"),
                cloture != null ? cloture.toLocalDate() : null,
                rs.getInt("version"),
                rs.getString("idCreateur"),
                rs.getString("idDernierModificateur"),
                rs.getString("idValidateur"),
                localDateTime(rs.getTimestamp("dateCreation")),
                localDateTime(rs.getTimestamp("dateSoumission")),
                localDateTime(rs.getTimestamp("dateValidation")),
                localDateTime(rs.getTimestamp("dateDerniereModification")),
                rs.getBoolean("dejaPubliee")
        );
    };

    public static final RowMapper<Publication> PUBLICATION = rs -> {
        Date dp = rs.getDate("datePublication");
        Date de = rs.getDate("dateExpiration");
        return new Publication(
                rs.getString("idPublication"),
                dp != null ? dp.toLocalDate() : null,
                de != null ? de.toLocalDate() : null,
                rs.getString("idAgent"),
                rs.getString("idOffre")
        );

    };

    public static final RowMapper<OffreImage> OFFRE_IMAGE = rs ->
            new OffreImage(
                    rs.getString("idImage"),
                    rs.getString("chemin"),
                    localDateTime(rs.getTimestamp("dateAjout")),
                    rs.getInt("ordre"),
                    rs.getString("idOffre")
            );

    public static final RowMapper<OffreCritere> OFFRE_CRITERE = rs ->
            new OffreCritere(
                    rs.getString("idOffre"),
                    rs.getString("idCritere")
            );

    public static final RowMapper<OffreCompetence> OFFRE_COMPETENCE = rs ->
            new OffreCompetence(
                    rs.getString("idOffre"),
                    rs.getString("idCompetence")
            );

    public static final RowMapper<OffrePrerequis> OFFRE_PREREQUIS = rs ->
            new OffrePrerequis(
                    rs.getString("idOffre"),
                    rs.getString("idPrerequis")
            );

    public static final RowMapper<OffreQualification> OFFRE_QUALIFICATION = rs ->
            new OffreQualification(
                    rs.getString("idOffre"),
                    rs.getString("idQualification")
            );

    private static java.time.LocalDateTime localDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}

