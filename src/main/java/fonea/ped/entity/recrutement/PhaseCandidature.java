package fonea.ped.entity.recrutement;

/**
 * Phase du parcours au moment d'un désistement ou d'une annulation (RG-26,
 * RG-29). La phase est déduite du statut courant, jamais choisie par le
 * client.
 */
public enum PhaseCandidature {
    CANDIDATURE,
    PRESELECTION,
    SELECTION,
    MISE_EN_STAGE
}

