package com.fitmeal.user.service;

import com.fitmeal.user.entity.User;
import com.fitmeal.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Seul point d'accès à l'utilisateur courant. Renvoie l'utilisateur démo jusqu'au sprint 6, où seule cette classe
 * changera pour lire l'utilisateur dans le JWT (US-11.3).
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    private final String demoUserEmail;

    public CurrentUserService(
            UserRepository userRepository, @Value("${fitmeal.demo-user-email}") String demoUserEmail) {
        this.userRepository = userRepository;
        this.demoUserEmail = demoUserEmail;
    }

    public User getCurrentUser() {
        return userRepository
                .findByEmail(demoUserEmail)
                .orElseThrow(() -> new IllegalStateException("Utilisateur démo absent : " + demoUserEmail));
    }

    /** Identifiant de l'utilisateur courant : ce que les autres domaines utilisent pour rattacher leurs données. */
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
