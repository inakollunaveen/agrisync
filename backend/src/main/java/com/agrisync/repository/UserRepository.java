package com.agrisync.repository;

import com.agrisync.entity.User;
import com.agrisync.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"role", "profile", "profile.village", "profile.village.mandal", "profile.village.mandal.district", "profile.village.mandal.district.state"})
    Optional<User> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"role", "profile", "profile.village", "profile.village.mandal", "profile.village.mandal.district", "profile.village.mandal.district.state"})
    Optional<User> findDetailedById(Long id);

    boolean existsByEmailIgnoreCase(String email);

    long countByRoleName(RoleName roleName);

    @EntityGraph(attributePaths = {"role", "profile", "profile.village", "profile.village.mandal", "profile.village.mandal.district", "profile.village.mandal.district.state"})
    @Query("SELECT u FROM User u LEFT JOIN u.profile p WHERE " +
           "(:roleName IS NULL OR u.role.name = :roleName) AND " +
           "(:search IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> searchUsers(@Param("roleName") RoleName roleName, @Param("search") String search, Pageable pageable);
}
