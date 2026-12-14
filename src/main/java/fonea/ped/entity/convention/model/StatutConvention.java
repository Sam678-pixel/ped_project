package fonea.ped.entity.convention.model;

/**
 * Statuts d'une convention, conformément à ped1.md (section 1.3).
 *
 * <p>La convention n'a pas de date d'expiration (RG-01) et passe à ACTIVE
 * dès son enregistrement (RG-02). Seule la résiliation y met fin.</p>
 */
public enum StatutConvention {
    ACTIVE,
    RESILIEE
}

