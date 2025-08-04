package com.ecommerce.user_service;

import com.ecommerce.user_service.dto.RegisterRequest;
import com.ecommerce.user_service.entity.User;
import com.ecommerce.user_service.repository.UserRepository;
import com.ecommerce.user_service.security.JwtUtil;
import com.ecommerce.user_service.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;
    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void register_ShouldCreateUserAndSendKafkaEvent() {
        // Arrange
        RegisterRequest req = new RegisterRequest();
        req.setUsername("john");
        req.setPassword("1234");
        req.setEmail("john@test.com");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("encodedPassword");

        // Mock saved user
        User savedUser = User.builder()
                .username("john")
                .password("encodedPassword")
                .email("john@test.com")
                .role("ROLE_USER")
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.registerAndReturnUser(req);

        // Assert
        assertEquals("john", result.getUsername());
        assertEquals("ROLE_USER", result.getRole());
        verify(userRepository).save(any(User.class));

        // Verify Kafka sends JSON payload
        verify(kafkaTemplate).send(eq("user.registered"),
                argThat(event -> event.contains("\"username\":\"john\"") && event.contains("\"email\":\"john@test.com\"")));
    }

    @Test
    void register_ShouldThrow_WhenUserExists() {
        // Arrange
        RegisterRequest req = new RegisterRequest();
        req.setUsername("john");
        req.setEmail("john@test.com");

        when(userRepository.existsByUsername("john")).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.registerAndReturnUser(req));
        assertEquals("User already exists", ex.getMessage());

        verify(userRepository, never()).save(any());
        verify(kafkaTemplate, never()).send(anyString(), anyString());
    }
}