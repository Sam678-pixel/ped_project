package fonea.ped.usecase.utilisateur.role;

import java.util.List;

public interface RoleHistoryRepository {
    RoleHistory save(RoleHistory history);
    List<RoleHistory> findByUtilisateurIdOrderByDateAffectationDesc(String idUtilisateur);
}
