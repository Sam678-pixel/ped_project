package fonea.ped.entity.Offres;

/**
 * Statuts d'une offre, conformément à ped1.md (RG-10).
 * Il n'existe pas de statut "Rejetee".
 */
public enum StatutOffre {
    BROUILLON,
    EN_ATTENTE,
    PUBLIEE,
    SUSPENDUE,
    CLOTUREE,
    RETIREE
}

