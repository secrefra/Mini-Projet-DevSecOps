package com.example.securetask.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Métriques métier et sécurité exposées sur /actuator/prometheus :
 *  - securetask_logins_total{result="success|failure"} : détecte une attaque par force brute ;
 *  - securetask_task_creations_total : activité de l'application.
 * Remarque : un nom de compteur finissant par "_created" est réservé par le format
 * Prometheus/OpenMetrics, d'où le nom "task.creations".
 */
@Component
public class SecurityMetrics {

    private final Counter loginSuccess;
    private final Counter loginFailure;
    private final Counter tasksCreated;

    public SecurityMetrics(MeterRegistry registry) {
        this.loginSuccess = Counter.builder("securetask.logins")
                .description("Tentatives de connexion")
                .tag("result", "success")
                .register(registry);
        this.loginFailure = Counter.builder("securetask.logins")
                .description("Tentatives de connexion")
                .tag("result", "failure")
                .register(registry);
        this.tasksCreated = Counter.builder("securetask.task.creations")
                .description("Nombre de tâches créées")
                .register(registry);
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        loginSuccess.increment();
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        loginFailure.increment();
    }

    public void taskCreated() {
        tasksCreated.increment();
    }
}
