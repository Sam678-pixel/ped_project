package fonea.ped.usecase.utilisateur.role;

public class RoleRequest {
    private String roleType;

    public RoleRequest() {}

    public RoleRequest(String roleType) {
        this.roleType = roleType;
    }

    public String getRoleType() { return roleType; }
    public void setRoleType(String roleType) { this.roleType = roleType; }
}
