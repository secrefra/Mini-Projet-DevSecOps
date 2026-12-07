package com.example.securetask.service;

import com.example.securetask.dto.RegistrationForm;
import com.example.securetask.dto.UserSummary;
import com.example.securetask.exception.UsernameAlreadyUsedException;
import com.example.securetask.model.AppUser;
import com.example.securetask.model.Role;
import com.example.securetask.repository.TaskRepository;
import com.example.securetask.repository.UserRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, TaskRepository taskRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Crée un compte USER. Le rôle n'est jamais choisi par le client. */
    @Transactional
    public AppUser register(RegistrationForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyUsedException();
        }
        AppUser user = userRepository.save(new AppUser(username, passwordEncoder.encode(form.getPassword()), Role.USER));
        // On journalise l'événement, jamais le mot de passe.
        log.info("Nouveau compte créé : {}", user.getUsername());
        return user;
    }

    /** Crée l'administrateur initial s'il n'existe pas encore. */
    @Transactional
    public boolean createAdminIfMissing(String username, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            return false;
        }
        userRepository.save(new AppUser(username, passwordEncoder.encode(rawPassword), Role.ADMIN));
        log.info("Compte administrateur initial créé : {}", username);
        return true;
    }

    @Transactional(readOnly = true)
    public AppUser getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Utilisateur authentifié introuvable"));
    }

    @Transactional(readOnly = true)
    public List<UserSummary> listUsers() {
        return userRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(u -> new UserSummary(u.getId(), u.getUsername(), u.getRole(), u.getCreatedAt(),
                        taskRepository.countByOwner(u)))
                .toList();
    }
}
