package com.expense.expense_tracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AuthTests extends IntegrationTest {

    @Autowired
    MockMvc mvc;

    private ResultActions send(String path, String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/" + path)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}
                        """.formatted(email, password)));
    }

    @Test
    void registersAndLogsIn() throws Exception {
        send("register", "a@example.com", "Passw0rd123").andExpect(status().isCreated());
        send("login", "a@example.com", "Passw0rd123").andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() throws Exception {
        send("register", "b@example.com", "Passw0rd123").andExpect(status().isCreated());
        send("register", "B@example.com", "Passw0rd123").andExpect(status().isConflict());
    }

    @Test
    void rejectsShortPassword() throws Exception {
        send("register", "c@example.com", "123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void wrongPasswordAndUnknownEmailLookTheSame() throws Exception {
        send("register", "d@example.com", "Passw0rd123")
                .andExpect(status().isCreated());

        for (String email : new String[]{"d@example.com", "nobody@example.com"}) {
            send("login", email, "WrongPass123")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Invalid email or password"));
        }
    }

    @Test
    void protectedPathNeedsToken() throws Exception {
        mvc.perform(get("/api/expenses")).andExpect(status().isUnauthorized());
    }
}
