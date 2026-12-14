package fonea.ped.entity.MiseEnStage;

/**
 * Statuts d'une mise en stage, conformément à ped1.md (section 1.3).
 * Le renouvellement ne crée pas un statut : la mise en stage reste EN_COURS
 * avec de nouvelles dates (RG-46 / RG-49).
 */
public enum StatutStage {
    EN_COURS,
    TERMINEE,
    DECROCHAGE,
    ANNULEE
}

