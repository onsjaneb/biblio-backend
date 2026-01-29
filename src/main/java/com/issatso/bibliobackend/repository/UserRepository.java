package com.issatso.bibliobackend.repository;

import com.issatso.bibliobackend.entity.User;
import com.issatso.bibliobackend.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Trouver un utilisateur par username
     */
    Optional<User> findByUsername(String username);

    /**
     * Trouver un utilisateur par email
     */
    Optional<User> findByEmail(String email);

    /**
     * Trouver tous les utilisateurs par rôle
     */
    List<User> findByRole(Role role);

    /**
     * Trouver les utilisateurs suspendus ou non
     */
    List<User> findBySuspended(boolean suspended);

    /**
     * Vérifier si un username existe
     */
    boolean existsByUsername(String username);

    /**
     * Vérifier si un email existe
     */
    boolean existsByEmail(String email);

    /**
     * Trouver les utilisateurs par rôle et statut de suspension
     */
    List<User> findByRoleAndSuspended(Role role, boolean suspended);

    /**
     * Rechercher des utilisateurs par nom ou prénom
     */
    @Query("SELECT u FROM User u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<User> searchUsers(@Param("search") String search);
}