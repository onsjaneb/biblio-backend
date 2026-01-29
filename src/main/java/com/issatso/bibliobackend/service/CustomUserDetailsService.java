package com.issatso.bibliobackend.service;

import com.issatso.bibliobackend.entity.User;
import com.issatso.bibliobackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;

@Service
@Transactional
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Charge un utilisateur depuis la base de données par son username
     * Cette méthode est appelée automatiquement par Spring Security lors de la connexion
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Rechercher l'utilisateur dans la base de données
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + username));

        // Convertir l'entité User en UserDetails de Spring Security
        return buildUserDetails(user);
    }

    /**
     * Construire un objet UserDetails à partir de notre entité User
     */
    private UserDetails buildUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(getAuthorities(user))
                .accountLocked(user.isSuspended())      // Bloquer si suspendu
                .accountExpired(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    /**
     * Récupérer les rôles/autorités de l'utilisateur
     */
    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        // Spring Security nécessite le préfixe "ROLE_" pour les rôles
        String roleName = "ROLE_" + user.getRole().name();
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }
}