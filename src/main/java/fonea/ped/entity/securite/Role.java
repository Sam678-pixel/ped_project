package fonea.ped.entity.securite;

import java.util.Objects;

/**
 * Role = (idRole VARCHAR(50), codeRole VARCHAR(50), libelleRole VARCHAR(50), actif BOOLEAN)
 */
public class Role {

    private String idRole;
    private String codeRole;
    private String libelleRole;
    private boolean actif;

    public Role(String idRole, String codeRole, String libelleRole) {
        this(idRole, codeRole, libelleRole, true);
    }

    public Role(String idRole, String codeRole, String libelleRole, boolean actif) {
        if (codeRole == null || codeRole.isBlank()) {
            throw new IllegalArgumentException("Le code du rôle est obligatoire.");
        }
        if (libelleRole == null || libelleRole.isBlank()) {
            throw new IllegalArgumentException("Le libellé du rôle est obligatoire.");
        }
        this.idRole = idRole;
        this.codeRole = codeRole;
        this.libelleRole = libelleRole;
        this.actif = actif;
    }

    public void renommer(String libelleRole) {
        if (libelleRole == null || libelleRole.isBlank()) {
            throw new IllegalArgumentException("Le libellé ne peut pas être vide.");
        }
        this.libelleRole = libelleRole;
    }

    /** Réactive le rôle : il peut de nouveau être attribué. */
    public void activer() {
        this.actif = true;
    }

    /** Désactive le rôle sans le supprimer. */
    public void desactiver() {
        this.actif = false;
    }

    public String getIdRole() { return idRole; }
    public String getCodeRole() { return codeRole; }
    public String getLibelleRole() { return libelleRole; }
    public boolean isActif() { return actif; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return Objects.equals(idRole, role.idRole);
    }
    @Override public int hashCode() { return Objects.hash(idRole); }
    @Override public String toString() {
        return "Role{idRole='" + idRole + "', codeRole='" + codeRole +
                "', libelleRole='" + libelleRole + "'}";
    }
}

