package fonea.ped.entity.recrutement;

/**
 * Motifs normalisés des décisions automatiques ou système sur une candidature.
 *
 * <p>Les motifs saisis par un utilisateur restent libres (RG-29) ; ces
 * constantes servent aux annulations déclenchées par le système afin que la
 * traçabilité soit lisible et testable.</p>
 */
public final class MotifsCandidature {

    public static final String RETRAIT_DIPLOME = "RETRAIT_DIPLOME";
    public static final String ANNULATION_SELECTION = "ANNULATION_SELECTION";
    public static final String ANNULATION_MISE_EN_STAGE = "ANNULATION_MISE_EN_STAGE";
    public static final String OFFRE_RETIREE = "OFFRE_RETIREE";
    public static final String CONVENTION_RESILIEE = "CONVENTION_RESILIEE";
    public static final String MISE_EN_STAGE_AILLEURS = "MISE_EN_STAGE_AILLEURS";
    public static final String DELAI_DEPASSE = "DELAI_DEPASSE";

    private MotifsCandidature() {
    }
}

