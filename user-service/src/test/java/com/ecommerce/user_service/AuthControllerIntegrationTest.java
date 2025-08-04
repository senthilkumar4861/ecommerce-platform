package com.ecommerce.user_service;

import com.ecommerce.user_service.dto.RegisterRequest;
import com.ecommerce.user_service.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;



@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1, topics = { "user.registered" })
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

  @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

   @Test
    void registerUser_ShouldReturnJwtToken() throws Exception {
    String body = "{ \"username\": \"jane" + System.currentTimeMillis() + "\", \"password\": \"secret\", \"email\": \"jane" + System.currentTimeMillis() + "@gmail.com\" }";


        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("token")));
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

}