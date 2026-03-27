package ma.fstg.security.repository;

import ma.fstg.security.entity.UserPrivilege;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserPrivilegeRepository extends JpaRepository<UserPrivilege, Long> {

    /**
     * Recherche un privilège par son code
     */
    Optional<UserPrivilege> findByCode(String code);

    /**
     * Recherche les privilèges par niveau
     */
    List<UserPrivilege> findByLevelGreaterThanEqual(Integer level);

    /**
     * Recherche les privilèges par défaut
     */
    List<UserPrivilege> findByIsDefaultTrue();
}