package fonea.ped.usecase.utilisateur.role;


import java.util.Collections;
import java.util.List;

import fonea.ped.entity.securite.Role;

public class RoleMapper {
    public RoleDto toDto(Role role) {
        return role == null ? null : new RoleDto(role.getCodeRole(), role.isActif(), role.getLibelleRole());
    }

    public Role toEntity(String idRole, String codeRole, String libelleRole, boolean actif) {
        return new Role(idRole, codeRole, libelleRole, actif);
    }

    public List<RoleDto> toDtoList(List<Role> roles) {
        return roles == null ? Collections.emptyList() : roles.stream().map(this::toDto).toList();
    }
}
