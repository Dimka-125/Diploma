package a.syrov.cloudservice.controller;

import a.syrov.cloudservice.dto.ErrorResponse;
import a.syrov.cloudservice.dto.LoginResponse;
import a.syrov.cloudservice.service.AuthService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest body) {
        try {
            String token = auth.login(body.getLogin(), body.getPassword());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Bad credentials", 400));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("auth-token") String token) {
        auth.logout(token);
        return ResponseEntity.ok().build();
    }

    @Data
    public static class LoginRequest {
        @NotBlank private String login;
        @NotBlank private String password;
    }
}
