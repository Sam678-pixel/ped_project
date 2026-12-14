package fonea.ped.usecase.utilisateur.role;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import fonea.ped.entity.securite.Utilisateur;

public class RoleHistoryService {

    private final RoleHistoryRepository roleHistoryRepository;

    public RoleHistoryService(RoleHistoryRepository roleHistoryRepository) {
        this.roleHistoryRepository = roleHistoryRepository;
    }

    public void enregistrerAffectation(Utilisateur utilisateur, String ancienRole, String nouveauRole) {
        roleHistoryRepository.save(new RoleHistory(utilisateur, ancienRole, nouveauRole, LocalDateTime.now()));
    }

    public void enregistrerRetrait(Utilisateur utilisateur, String roleRetire) {
        roleHistoryRepository.save(new RoleHistory(utilisateur, roleRetire, null, LocalDateTime.now()));
    }

    public java.util.List<RoleHistoryDto> getHistoriqueByUtilisateur(String idUtilisateur) {
        return roleHistoryRepository.findByUtilisateurIdOrderByDateAffectationDesc(idUtilisateur).stream()
                .map(history -> new RoleHistoryDto(
                        history.getId(),
                        history.getDateAffectation(),
                        history.getAncienRoleType(),
                        history.getNouveauRoleType(),
                        history.getUtilisateur().getEmail()))
                .collect(java.util.stream.Collectors.toList());
    }
}
