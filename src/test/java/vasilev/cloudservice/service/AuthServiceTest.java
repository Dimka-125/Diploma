package vasilev.cloudservice.service;

import vasilev.cloudservice.entity.User;
import vasilev.cloudservice.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .login("user")
                .password("password")
                .token(null)
                .build();
    }

    @Test
    void login_ok_generatesToken_andSaves() {
        when(userRepository.findByLogin("user")).thenReturn(Optional.of(user));

        String token = authService.login("user", "password");

        assertThat(token).isNotBlank();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getToken()).isEqualTo(token);
    }

    @Test
    void login_badPassword_throws() {
        when(userRepository.findByLogin("user")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login("user", "wrong"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Bad credentials");

        verify(userRepository, never()).save(any());
    }

    @Test
    void logout_clearsToken_whenExists() {
        user.setToken("abc");
        when(userRepository.findByToken("abc")).thenReturn(Optional.of(user));

        authService.logout("abc");

        assertThat(user.getToken()).isNull();
        verify(userRepository).save(user);
    }

    @Test
    void getByLogin_ok() {
        when(userRepository.findByLogin("user")).thenReturn(Optional.of(user));

        User found = authService.getByLogin("user");
        assertThat(found).isSameAs(user);
    }

    @Test
    void getByLogin_notFound_throws() {
        when(userRepository.findByLogin("user")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getByLogin("user"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void getByToken_ok() {
        user.setToken("tkn");
        when(userRepository.findByToken("tkn")).thenReturn(Optional.of(user));

        User found = authService.getByToken("tkn");
        assertThat(found).isSameAs(user);
    }

    @Test
    void getByToken_bad_throwsSecurity() {
        when(userRepository.findByToken("bad")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getByToken("bad"))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Unauthorized");
    }
}
