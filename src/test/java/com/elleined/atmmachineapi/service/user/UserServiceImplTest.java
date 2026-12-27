package com.elleined.atmmachineapi.service.user;

import com.elleined.atmmachineapi.exception.resource.DuplicateResourceException;
import com.elleined.atmmachineapi.exception.resource.ResourceNotFoundException;
import com.elleined.atmmachineapi.jwt.JWTService;
import com.elleined.atmmachineapi.mapper.UserMapper;
import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void login_authenticatedUser_returnsJwtToken() {
        // Arrange
        String email = "alice@example.com";
        String password = "secret";
        String expectedToken = "jwt-token";
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(jwtService.generateToken(eq(email))).thenReturn(expectedToken);

        // Act
        String token = userService.login(email, password);

        // Assert
        assertThat(token).isEqualTo(expectedToken);
        verify(jwtService).generateToken(eq(email));
    }

    @Test
    void login_unauthenticatedUser_throwsUsernameNotFoundException() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);

        // Act
        Throwable thrown = catchThrowable(() -> userService.login("alice@example.com", "wrong"));

        // Assert
        assertThat(thrown).isInstanceOf(UsernameNotFoundException.class);
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void save_newEmail_encodesPasswordAndSavesUser() {
        // Arrange
        String name = "Alice";
        String email = "alice@example.com";
        String rawPassword = "secret";
        String encodedPassword = "encoded-password";
        User mappedUser = User.builder().name(name).email(email).password(encodedPassword).build();
        when(userRepository.findByEmail(eq(email))).thenReturn(Optional.empty());
        when(passwordEncoder.encode(eq(rawPassword))).thenReturn(encodedPassword);
        when(userMapper.toEntity(eq(name), eq(email), eq(encodedPassword))).thenReturn(mappedUser);

        // Act
        User result = userService.save(name, email, rawPassword);

        // Assert
        assertThat(result).isSameAs(mappedUser);
        verify(userRepository).save(eq(mappedUser));
    }

    @Test
    void save_duplicateEmail_throwsDuplicateResourceException() {
        // Arrange
        String email = "alice@example.com";
        User existing = User.builder().id(1).email(email).build();
        when(userRepository.findByEmail(eq(email))).thenReturn(Optional.of(existing));

        // Act
        Throwable thrown = catchThrowable(() -> userService.save("Alice", email, "secret"));

        // Assert
        assertThat(thrown).isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getById_missingUser_throwsResourceNotFoundException() {
        // Arrange
        when(userRepository.findById(eq(99))).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> userService.getById(99));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getByUUID_existingUser_returnsUser() {
        // Arrange
        String uuid = "uuid-123";
        User user = User.builder().id(1).uuid(uuid).build();
        when(userRepository.findByUUID(eq(uuid))).thenReturn(Optional.of(user));

        // Act
        User result = userService.getByUUID(uuid);

        // Assert
        assertThat(result).isSameAs(user);
    }
}
