/*
 * Banana Game – BananaGameApiTest.java
 * Automated tests for the backend. They start the whole app with an in-memory database
 * and send real HTTP-style requests. Run: right-click this file in IntelliJ → Run.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.bananagame.user.User;
import com.bananagame.user.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BananaGameApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    // Register a player and return their logged-in session
    private MockHttpSession register(String username) throws Exception {
        String json = """
                {"username":"%s","email":"%s@test.com","password":"password123"}
                """.formatted(username, username);
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void passwordIsStoredAsBcryptHashNotPlainText() throws Exception {
        register("hashcheck");
        User user = users.findByUsernameIgnoreCase("hashcheck").orElseThrow();
        assertThat(user.getPasswordHash()).isNotEqualTo("password123");
        assertThat(user.getPasswordHash()).startsWith("$2a$12$"); // BCrypt, strength 12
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
                        .content("{\"username\":\"TAKEN\",\"email\":\"other@test.com\",\"password\":\"password123\"}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"shortpw\",\"email\":\"s@test.com\",\"password\":\"123\"}"))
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
}
