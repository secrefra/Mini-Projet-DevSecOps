package com.example.securetask.repository;

import com.example.securetask.model.AppUser;
import com.example.securetask.model.Task;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Toutes les recherches filtrent par propriétaire : c'est la protection
 * contre l'accès aux tâches d'un autre utilisateur (OWASP A01, IDOR).
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByOwnerOrderByCreatedAtDesc(AppUser owner);

    Optional<Task> findByIdAndOwner(Long id, AppUser owner);

    long countByOwner(AppUser owner);
}
