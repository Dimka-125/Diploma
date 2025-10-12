package a.syrov.cloudservice.config;

import a.syrov.cloudservice.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthService authService;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(reg -> reg
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/openapi.yaml"
                        ).permitAll()

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/login", "/logout").permitAll()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(new TokenFilter(authService), BasicAuthenticationFilter.class);

        return http.build();
    }

    static class TokenFilter extends BasicAuthenticationFilter {
        private final AuthService auth;

        public TokenFilter(AuthService auth) {
            super(authentication -> authentication);
            this.auth = auth;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws IOException, ServletException {

            String path = req.getRequestURI();
            System.out.println(">>> Filter: incoming request " + path);

            if (path.contains("/swagger") || path.contains("/v3") ||
                    path.endsWith("/login") || path.endsWith("/logout")) {
                chain.doFilter(req, res);
                return;
            }

            String token = req.getHeader("auth-token");
            System.out.println(">>> Filter: header auth-token = " + token);

            if (token == null || token.isBlank()) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing auth-token header");
                return;
            }

            if (token.startsWith("Bearer ")) {
                token = token.substring(7).trim();
            }

            System.out.println(">>> Filter: cleaned token = " + token);

            try {
                var user = auth.getByToken(token);
                Authentication authn = new UsernamePasswordAuthenticationToken(
                        user.getLogin(),
                        null,
                        List.of(new SimpleGrantedAuthority("USER"))
                );
                SecurityContextHolder.getContext().setAuthentication(authn);
                chain.doFilter(req, res);
            } catch (SecurityException e) {
                System.out.println(">>> Filter: invalid token -> " + e.getMessage());
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            }
        }
    }
}
