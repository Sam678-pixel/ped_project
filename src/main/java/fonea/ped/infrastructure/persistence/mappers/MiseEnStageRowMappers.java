package fonea.ped.infrastructure.persistence.mappers;

import fonea.ped.entity.MiseEnStage.Decrochage;
import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.Renouvellement;
import fonea.ped.entity.MiseEnStage.StatutStage;

import java.sql.Date;
import java.sql.Timestamp;

public final class MiseEnStageRowMappers {

    private MiseEnStageRowMappers() {}

    public static final RowMapper<MiseEnStage> MISE_EN_STAGE = rs -> {
        Date debut = rs.getDate("dateDebut");
        Date fin = rs.getDate("dateFin");
        String statut = rs.getString("StatutStage");
        Timestamp annulation = rs.getTimestamp("dateAnnulation");
        return new MiseEnStage(
                rs.getString("idMiseStage"),
                debut != null ? debut.toLocalDate() : null,
                fin != null ? fin.toLocalDate() : null,
                statut != null ? StatutStage.valueOf(statut) : null,
                rs.getString("idSelection"),
                rs.getString("idEntreprise"),
                rs.getString("idAuteurAnnulation"),
                annulation != null ? annulation.toLocalDateTime() : null,
                rs.getString("motifAnnulation"),
                rs.getBoolean("sansInsertion")
        );
    };

    public static final RowMapper<Decrochage> DECROCHAGE = rs -> {
        Date date = rs.getDate("DateDecrochage");
        return new Decrochage(
                rs.getString("idDecrochage"),
                date != null ? date.toLocalDate() : null,
                rs.getString("idMiseStage"),
                rs.getString("idAuteur"),
                rs.getString("idMotifDecrochage"),
                rs.getString("motif")
        );
    };

    public static final RowMapper<Renouvellement> RENOUVELLEMENT = rs -> {
        Date debut = rs.getDate("dateDebut");
        Date fin = rs.getDate("dateFin");
        return new Renouvellement(
                rs.getString("idRenouvellement"),
                debut != null ? debut.toLocalDate() : null,
                fin != null ? fin.toLocalDate() : null,
                rs.getString("idMiseStage")
        );
    };
}

