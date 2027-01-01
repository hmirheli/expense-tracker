package com.expense.expense_tracker;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ExpenseTests extends IntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void userCannotSeeOrChangeAnotherUsersExpense() throws Exception {
        String alice = newUser();
        String bob = newUser();
        int category = newCategory(alice);
        String body = expense(category);

        String created = mvc.perform(json(post("/api/expenses"), alice, body)
                        .header("Idempotency-Key", "k1"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = "/api/expenses/" + JsonPath.<Integer>read(created, "$.id");

        mvc.perform(get(url).header("Authorization", bob)).andExpect(status().isNotFound());
        mvc.perform(json(put(url), bob, body)).andExpect(status().isNotFound());
        mvc.perform(delete(url).header("Authorization", bob)).andExpect(status().isNotFound());
        mvc.perform(json(post("/api/expenses"), bob, body).header("Idempotency-Key", "k2"))
                .andExpect(status().isNotFound());
        mvc.perform(get(url).header("Authorization", alice)).andExpect(status().isOk());
    }

    @Test
    void sameCreatesOnlyOneExpense() throws Exception {
        String token = newUser();
        String body = expense(newCategory(token));

        mvc.perform(json(post("/api/expenses"), token, body).header("Idempotency-Key", "k"))
                .andExpect(status().isCreated());

        mvc.perform(json(post("/api/expenses"), token, body).header("Idempotency-Key", "k"))
                .andExpect(status().isOk());

        String list = mvc.perform(get("/api/expenses").header("Authorization", token))
                .andReturn().getResponse().getContentAsString();

        assertEquals(1, JsonPath.<Integer>read(list, "$.length()"));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request,
                                               String token, String body) {
        return request.header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private String expense(int categoryId) {
        return """
                {"categoryId": %d,"amount": 4.50 ,"spentAt": "2027-01-01"}
                """.formatted(categoryId);
    }

    private String newUser() throws Exception {
        String body = """
                {"email": "%s@example.com","password": "Passw0rd123"}
                """.formatted(UUID.randomUUID());

        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(body));

        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();

        return "Bearer " + JsonPath.<String>read(response, "$.accessToken");
    }

    private int newCategory(String token) throws Exception {
        String response = mvc.perform(json(post("/api/categories"), token, "{\"name\":\"Coffee\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Integer>read(response, "$.id");
    }
}
