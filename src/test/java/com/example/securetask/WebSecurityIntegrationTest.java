package com.example.securetask;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.securetask.repository.TaskRepository;
import com.example.securetask.repository.UserRepository;
import com.example.securetask.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Tests d'intégration du site web : authentification, CSRF, XSS, rôles, en-têtes. */
@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.findByUsername("carol").ifPresent(userRepository::delete);
        userService.register(TestUsers.form("carol"));
    }

    @Test
    void homeAndLogin_arePublic_withSecurityHeaders() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")));
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void tasksPage_requiresLogin() throws Exception {
        mvc.perform(get("/tasks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void formLogin_withValidCredentials_redirectsToTasks() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", "carol").param("password", TestUsers.PASSWORD))
                .andExpect(redirectedUrl("/tasks"));
    }

    @Test
    void formLogin_withBadPassword_showsGenericError() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", "carol").param("password", "faux"))
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void postWithoutCsrfToken_isForbidden() throws Exception {
        mvc.perform(post("/tasks").with(user("carol")).param("title", "Sans jeton").param("priority", "LOW")
                        .param("status", "TODO"))
                .andExpect(status().isForbidden());
    }

    @Test
    void taskTitle_isHtmlEscaped() throws Exception {
        mvc.perform(post("/tasks").with(user("carol")).with(csrf())
                        .param("title", "<script>alert(1)</script>").param("priority", "LOW").param("status", "TODO"))
                .andExpect(redirectedUrl("/tasks"));

        mvc.perform(get("/tasks").with(user("carol")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")))
                .andExpect(content().string(not(containsString("<script>alert(1)</script>"))));
    }

    @Test
    void register_withWeakPassword_isRejected() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "dave").param("password", "faible").param("confirmPassword", "faible"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("entre 12 et 128 caractères")));
    }

    @Test
    void register_withValidData_redirectsToLogin() throws Exception {
        userRepository.findByUsername("erin").ifPresent(userRepository::delete);
        mvc.perform(post("/register").with(csrf())
                        .param("username", "erin").param("password", TestUsers.PASSWORD)
                        .param("confirmPassword", TestUsers.PASSWORD))
                .andExpect(redirectedUrl("/login?registered"));
    }

    @Test
    void adminPage_isForbiddenForUser_andAllowedForAdmin() throws Exception {
        mvc.perform(get("/admin/users").with(user("carol").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/users").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void unknownTask_showsNeutral404Page() throws Exception {
        mvc.perform(get("/tasks/999999/edit").with(user("carol")))
                .andExpect(status().isNotFound())
                .andExpect(content().string(not(containsString("Exception"))));
    }
}
