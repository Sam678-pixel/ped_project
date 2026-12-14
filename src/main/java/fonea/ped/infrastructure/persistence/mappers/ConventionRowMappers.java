package fonea.ped.infrastructure.persistence.mappers;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;

import java.sql.Date;

public final class ConventionRowMappers {

    private ConventionRowMappers() {}

    public static final RowMapper<Convention> CONVENTION = rs -> {
        Date de = rs.getDate("dateEffet");
        return new Convention(
                rs.getString("idConvention"),
                de != null ? de.toLocalDate() : null,
                rs.getObject("tauxFonea") != null ? rs.getDouble("tauxFonea") : null,
                rs.getObject("tauxEntreprise") != null ? rs.getDouble("tauxEntreprise") : null,
                rs.getString("StatutConvention") != null ? StatutConvention.valueOf(rs.getString("StatutConvention")) : null,
                rs.getString("TypeConvention") != null ? new TypeConvention(rs.getString("TypeConvention")) : null,
                rs.getString("idEntreprise"),
                rs.getString("cheminPdf"),
                rs.getString("hashPdf")
        );
    };

    public static final RowMapper<Resiliation> RESILIATION = rs -> {
        Date dr = rs.getDate("dateResiliation");
        return new Resiliation(
                rs.getString("idResiliation"),
                dr != null ? dr.toLocalDate() : null,
                rs.getString("initiateur"),
                rs.getString("idConvention"),
                null,
                rs.getString("precision")
        );
    };
}

