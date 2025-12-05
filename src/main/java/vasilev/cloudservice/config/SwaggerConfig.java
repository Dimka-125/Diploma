package vasilev.cloudservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springdoc.core.models.GroupedOpenApi;

@Configuration
public class SwaggerConfig {

    @Bean
    public GroupedOpenApi cloudApiGroup() {
        return GroupedOpenApi.builder()
                .group("cloud-api")
                .pathsToMatch("/login", "/logout", "/file", "/list")
                .build();
    }

}
