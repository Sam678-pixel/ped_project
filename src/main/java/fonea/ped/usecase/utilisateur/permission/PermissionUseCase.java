package fonea.ped.usecase.utilisateur.permission;

import fonea.ped.entity.securite.Permission;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'usage et orchestration liÃ©s aux permissions (module C).
 */
@Service
@Transactional
public class PermissionUseCase {

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public PermissionUseCase(PermissionRepository permissionRepository,
                             RolePermissionRepository rolePermissionRepository) {
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }
}
