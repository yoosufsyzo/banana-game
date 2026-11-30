/*
 * Banana Game – BananaGameApiTest.java
 * Automated tests for the backend. They start the whole app with an in-memory database
 * and send real HTTP-style requests. Run: right-click this file in IntelliJ → Run.
 *
 * The email is NOT really sent in the tests: EmailService is replaced by a fake (@MockBean),
 * and the test reads the 6-digit code that the app "sent".
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.bananagame.auth.EmailService;
import com.bananagame.user.User;
import com.bananagame.user.UserRepository;
import com.bananagame.user.UserRole;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BananaGameApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    // Fake email: we don't send real emails in tests
    @MockBean
    private EmailService emailService;

    // Ask for a sign-up code, then read the code the "email" contained
    private String requestCodeFor(String email) throws Exception {
        mvc.perform(post("/api/auth/send-code").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\"}".formatted(email)))
                .andExpect(status().isOk());
        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendVerificationCode(eq(email), code.capture());
        return code.getValue(); // the newest code
    }

    // Full sign-up (code + register) and then log in, so we get a logged-in session
    private MockHttpSession register(String username) throws Exception {
        String email = username + "@test.com";
        String code = requestCodeFor(email);
        String json = """
                {"username":"%s","email":"%s","password":"password123","code":"%s"}
                """.formatted(username, email, code);
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username));

        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"password123\"}".formatted(username)))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) login.getRequest().getSession(false);
    }

    @Test
    void passwordIsStoredAsBcryptHashNotPlainText() throws Exception {
        register("hashcheck");
        User user = users.findByUsernameIgnoreCase("hashcheck").orElseThrow();
        assertThat(user.getPasswordHash()).isNotEqualTo("password123");
        assertThat(user.getPasswordHash()).startsWith("$2a$12$"); // BCrypt, strength 12
    }

    @Test
    void registrationNeedsTheEmailCodeAndDoesNotLogIn() throws Exception {
        String code = requestCodeFor("newbie@test.com");
        String wrongCode = code.equals("000000") ? "111111" : "000000";

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newbie\",\"email\":\"newbie@test.com\",\"password\":\"password123\",\"code\":\"%s\"}"
                                .formatted(wrongCode)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("That code is not correct."));

        MvcResult result = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newbie\",\"email\":\"newbie@test.com\",\"password\":\"password123\",\"code\":\"%s\"}"
                                .formatted(code)))
                .andExpect(status().isCreated())
                .andReturn();

        // Registering must NOT log the player in
        assertThat(result.getRequest().getSession(false)).isNull();
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());

        // The email now belongs to an account, so the same details can't be used again
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newbie2\",\"email\":\"newbie@test.com\",\"password\":\"password123\",\"code\":\"%s\"}"
                                .formatted(code)))
                .andExpect(status().isConflict());
    }

    @Test
    void newPlayersAreUsersNotAdmins() throws Exception {
        register("normalplayer");
        assertThat(users.findByUsernameIgnoreCase("normalplayer").orElseThrow().getRole())
                .isEqualTo(UserRole.USER);
    }

    @Test
    void adminPagesNeedAnAdminAccount() throws Exception {
        MockHttpSession player = register("justaplayer");
        mvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users").session(player))
                .andExpect(status().isForbidden());

        MockHttpSession admin = register("theadmin");
        User adminUser = users.findByUsernameIgnoreCase("theadmin").orElseThrow();
        adminUser.makeAdmin();
        users.save(adminUser);

        mvc.perform(get("/api/admin/users").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").exists());
    }

    @Test
    void meReturnsThePlayerWhenLoggedInAnd401WhenNot() throws Exception {
        MockHttpSession session = register("meplayer");
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("meplayer"));

        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordGivesTheSameMessageAsUnknownUser() throws Exception {
        register("loginplayer");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"loginplayer\",\"password\":\"wrongpass1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password."));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nobody\",\"password\":\"wrongpass1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password."));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"loginplayer\",\"password\":\"password123\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void duplicateUsernameAndShortPasswordAreRejected() throws Exception {
        register("taken");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"TAKEN\",\"email\":\"other@test.com\",\"password\":\"password123\",\"code\":\"000000\"}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"shortpw\",\"email\":\"s@test.com\",\"password\":\"123\",\"code\":\"000000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password must be 8–72 characters."));
    }

    @Test
    void savingAScoreNeedsLoginAndAppearsOnTheLeaderboard() throws Exception {
        String score = "{\"difficulty\":\"HARD\",\"score\":270,\"correct\":9}";

        // Not logged in → 401
        mvc.perform(post("/api/scores").contentType(MediaType.APPLICATION_JSON).content(score))
                .andExpect(status().isUnauthorized());

        // Logged in → saved
        MockHttpSession session = register("scorer");
        mvc.perform(post("/api/scores").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content(score))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/leaderboard").param("difficulty", "HARD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("scorer"))
                .andExpect(jsonPath("$[0].score").value(270));
    }

    @Test
    void impossibleScoresAreRejected() throws Exception {
        MockHttpSession session = register("cheater");
        mvc.perform(post("/api/scores").session(session).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"difficulty\":\"EASY\",\"score\":99999,\"correct\":10}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/scores").session(session).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"difficulty\":\"EASY\",\"score\":500,\"correct\":50}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        MockHttpSession session = register("leaver");
        mvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void adminCanChangeRolesAndDeletePlayersButNotThemselves() throws Exception {
        MockHttpSession admin = register("boss");
        User bossUser = users.findByUsernameIgnoreCase("boss").orElseThrow();
        bossUser.makeAdmin();
        users.save(bossUser);
        register("victim");
        Long victimId = users.findByUsernameIgnoreCase("victim").orElseThrow().getId();

        mvc.perform(patch("/api/admin/users/" + victimId + "/role").session(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isNoContent());
        assertThat(users.findByUsernameIgnoreCase("victim").orElseThrow().getRole()).isEqualTo(UserRole.ADMIN);

        mvc.perform(delete("/api/admin/users/" + bossUser.getId()).session(admin))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/admin/users/" + victimId).session(admin))
                .andExpect(status().isNoContent());
        assertThat(users.findByUsernameIgnoreCase("victim")).isEmpty();
    }
}
