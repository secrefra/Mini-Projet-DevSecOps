package com.example.securetask;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.securetask.model.AppUser;
import com.example.securetask.repository.TaskRepository;
import com.example.securetask.repository.UserRepository;
import com.example.securetask.service.TaskService;
import com.example.securetask.service.UserService;
import com.example.securetask.dto.TaskForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Tests d'intégration de l'API REST : application complète + base H2. */
@SpringBootTest
@AutoConfigureMockMvc
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserService userService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TaskRepository taskRepository;

    private AppUser alice;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.findByUsername("alice").ifPresent(userRepository::delete);
        userRepository.findByUsername("mallory").ifPresent(userRepository::delete);
        alice = userService.register(TestUsers.form("alice"));
        userService.register(TestUsers.form("mallory"));
    }

    @Test
    void anonymousRequest_isRejectedWith401() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPassword_isRejectedWith401() throws Exception {
        mvc.perform(get("/api/tasks").with(httpBasic("alice", "mauvais-mot-de-passe")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createThenList_returnsOnlyOwnTasks() throws Exception {
        mvc.perform(post("/api/tasks").with(httpBasic("alice", TestUsers.PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Écrire le README\",\"priority\":\"HIGH\",\"status\":\"TODO\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Écrire le README"))
                .andExpect(jsonPath("$.owner").doesNotExist());

        mvc.perform(get("/api/tasks").with(httpBasic("alice", TestUsers.PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/tasks").with(httpBasic("mallory", TestUsers.PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void otherUser_cannotReadUpdateOrDelete_task() throws Exception {
        // OWASP A01 : Mallory essaie d'accéder à la tâche d'Alice en devinant son identifiant (IDOR).
        TaskForm form = new TaskForm();
        form.setTitle("Secret d'Alice");
        Long id = taskService.createTask(form, alice).getId();

        mvc.perform(get("/api/tasks/" + id).with(httpBasic("mallory", TestUsers.PASSWORD)))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/tasks/" + id).with(httpBasic("mallory", TestUsers.PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Piraté\",\"priority\":\"LOW\",\"status\":\"DONE\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/tasks/" + id).with(httpBasic("mallory", TestUsers.PASSWORD)))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/tasks/" + id).with(httpBasic("alice", TestUsers.PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Secret d'Alice"));
    }

    @Test
    void invalidTask_isRejectedWith400_andFieldErrors() throws Exception {
        String tooLong = "x".repeat(101);
        mvc.perform(post("/api/tasks").with(httpBasic("alice", TestUsers.PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + tooLong + "\",\"priority\":\"HIGH\",\"status\":\"TODO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void malformedJson_isRejectedWith400_withoutInternalDetails() throws Exception {
        mvc.perform(post("/api/tasks").with(httpBasic("alice", TestUsers.PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Requête mal formée"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void clientCannotChooseOwnerOrId() throws Exception {
        mvc.perform(post("/api/tasks").with(httpBasic("mallory", TestUsers.PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":999,\"owner\":{\"username\":\"alice\"},\"title\":\"Test\",\"priority\":\"LOW\",\"status\":\"TODO\"}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/tasks").with(httpBasic("alice", TestUsers.PASSWORD)))
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
