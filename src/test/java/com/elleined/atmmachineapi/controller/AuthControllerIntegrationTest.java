package com.elleined.atmmachineapi.controller;

import com.elleined.atmmachineapi.config.SecurityConfiguration;
import com.elleined.atmmachineapi.dto.UserDTO;
import com.elleined.atmmachineapi.jwt.JWTService;
import com.elleined.atmmachineapi.mapper.UserMapper;
import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {LoginController.class, RegisterController.class})
@Import(SecurityConfiguration.class)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private JWTService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void loginFlow_validCredentials_returnsOkWithToken() throws Exception {
        // Arrange
        String email = "alice@example.com";
        String password = "secret";
        String expectedToken = "jwt-token-value";
        when(userService.login(eq(email), eq(password))).thenReturn(expectedToken);

        // Act
        ResultActions result = mockMvc.perform(
                post("/login")
                        .param("email", email)
                        .param("password", password)
        );

        // Assert
        result.andExpect(status().isOk())
                .andExpect(content().string(expectedToken));
        verify(userService).login(eq(email), eq(password));
    }

    @Test
    void registerFlow_validUser_returnsCreatedUserDto() throws Exception {
        // Arrange
        String name = "Alice";
        String email = "alice@example.com";
        String password = "secret";
        User savedUser = User.builder()
                .id(1)
                .name(name)
                .email(email)
                .uuid("uuid-123")
                .balance(BigDecimal.ZERO)
                .build();
        UserDTO expectedDto = UserDTO.builder()
                .id(1)
                .name(name)
                .email(email)
                .uuid("uuid-123")
                .balance(BigDecimal.ZERO)
                .build();
        when(userService.save(eq(name), eq(email), eq(password))).thenReturn(savedUser);
        when(userMapper.toDTO(any(User.class))).thenReturn(expectedDto);

        // Act
        ResultActions result = mockMvc.perform(
                post("/register")
                        .param("name", name)
                        .param("email", email)
                        .param("password", password)
        );

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.uuid").value("uuid-123"));
        verify(userService).save(eq(name), eq(email), eq(password));
        verify(userMapper).toDTO(any(User.class));
    }
}
