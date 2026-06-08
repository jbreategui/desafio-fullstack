package cl.previred.users.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI usersOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Users API - Mantenedor de Usuarios")
                        .description("API RESTful para el CRUD de usuarios del desafío Fullstack (Java 17 + Spring Boot 3.4.x)")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Bryan Reategui")
                                .email("jbreategui.r@gmail.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://opensource.org/licenses/Apache-2.0")));
    }
}
