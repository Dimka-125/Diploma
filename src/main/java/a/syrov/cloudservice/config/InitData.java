package a.syrov.cloudservice.config;

import a.syrov.cloudservice.entity.User;
import a.syrov.cloudservice.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InitData {
    @Bean
    CommandLineRunner init(UserRepository users){
        return args -> {
            if (users.findByLogin("user").isEmpty()) {
                users.save(User.builder().login("user").password("password").build());
            }
        };
    }
}
