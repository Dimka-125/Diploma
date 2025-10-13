package a.syrov.cloudservice.service;

import a.syrov.cloudservice.entity.User;
import a.syrov.cloudservice.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;

    @Transactional
    public String login(String login, String password) {
        User u = users.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Bad credentials"));

        if (!u.getPassword().equals(password)) {
            throw new IllegalArgumentException("Bad credentials");
        }

        String token = UUID.randomUUID().toString();
        u.setToken(token);
        users.save(u);

        log.info("LOGIN user={} token={}", login, token);
        return token;
    }

    public void logout(String token) {
        Optional<User> u = users.findByToken(token);
        u.ifPresent(user -> {
            user.setToken(null);
            users.save(user);
        });
    }

    public User getByLogin(String login) {
        log.debug("GET_BY_LOGIN {}", login);
        return users.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User getByToken(String token) {
        log.debug("GET_BY_TOKEN {}", token);
        return users.findByToken(token)
                .orElseThrow(() -> new SecurityException("Unauthorized"));
    }
}
