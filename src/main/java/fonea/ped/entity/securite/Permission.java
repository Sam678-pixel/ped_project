package fonea.ped.entity.securite;

import java.util.Objects;

/**
 * Permission = (idPermission VARCHAR(50), codePermission VARCHAR(50),
 *               description TEXT, actif BOOLEAN)
 *
 * <p>Une permission désactivée reste associée aux rôles, mais n'est plus
 * accordée aux utilisateurs au moment de la connexion : elle devient
 * indisponible sans être supprimée.</p>
 */
public class Permission {

    private String idPermission;
    private String codePermission;
    private String description;
    private boolean actif;

    public Permission(String idPermission, String codePermission, String description) {
        this(idPermission, codePermission, description, true);
    }

    public Permission(String idPermission, String codePermission, String description,
                      boolean actif) {
        if (codePermission == null || codePermission.isBlank()) {
            throw new IllegalArgumentException("Le code de la permission est obligatoire.");
        }
        this.idPermission = idPermission;
        this.codePermission = codePermission;
        this.description = description;
        this.actif = actif;
    }

    /** Met à jour les métadonnées (code et description) de la permission. */
    public void modifier(String codePermission, String description) {
        if (codePermission == null || codePermission.isBlank()) {
            throw new IllegalArgumentException("Le code de la permission est obligatoire.");
        }
        this.codePermission = codePermission;
        this.description = description;
    }

    /** Rend la permission de nouveau disponible. */
    public void activer() {
        this.actif = true;
    }

    /** Rend la permission indisponible sans la supprimer. */
    public void desactiver() {
        this.actif = false;
    }

    public String getIdPermission() { return idPermission; }
    public String getCodePermission() { return codePermission; }
    public String getDescription() { return description; }
    public boolean isActif() { return actif; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Permission that = (Permission) o;
        return Objects.equals(idPermission, that.idPermission);
    }
    @Override public int hashCode() { return Objects.hash(idPermission); }
    @Override public String toString() {
        return "Permission{idPermission='" + idPermission +
                "', codePermission='" + codePermission +
                "', actif=" + actif + "}";
    }
}

