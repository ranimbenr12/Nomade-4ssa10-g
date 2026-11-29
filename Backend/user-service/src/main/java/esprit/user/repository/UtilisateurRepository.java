package esprit.user.repository;

import esprit.user.entity.Role;
import esprit.user.entity.StatutCompte;
import esprit.user.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {

    boolean existsByEmail(String email);

    boolean existsByKeycloakId(String keycloakId);

    Optional<Utilisateur> findByKeycloakId(String keycloakId);

    List<Utilisateur> findByRole(Role role);

    List<Utilisateur> findByStatut(StatutCompte statut);

    List<Utilisateur> findByRoleAndStatut(Role role, StatutCompte statut);
}
