package fonea.ped.usecase.utilisateur.role;

public class RoleResponse {
    private String idUtilisateur;
    private String login;
    private RoleDto roleActuel;
    private java.util.List<RoleDto> roles;

    public RoleResponse() {
        this.roles = java.util.Collections.emptyList();
    }

    public RoleResponse(String idUtilisateur, String login, RoleDto roleActuel, java.util.List<RoleDto> roles) {
        this.idUtilisateur = idUtilisateur;
        this.login = login;
        this.roleActuel = roleActuel;
        this.roles = roles != null ? roles : java.util.Collections.emptyList();
    }

    public String getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(String idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public RoleDto getRoleActuel() { return roleActuel; }
    public void setRoleActuel(RoleDto roleActuel) { this.roleActuel = roleActuel; }
    public java.util.List<RoleDto> getRoles() { return roles; }
    public void setRoles(java.util.List<RoleDto> roles) { this.roles = roles; }
}
