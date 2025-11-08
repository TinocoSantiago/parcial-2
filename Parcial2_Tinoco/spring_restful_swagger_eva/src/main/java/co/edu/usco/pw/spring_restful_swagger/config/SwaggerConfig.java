package co.edu.usco.pw.spring_restful_swagger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API RESTful con Spring Boot y Swagger")
                        .description("Documentación automática generada por SpringDoc OpenAPI")
                        .version("1.0"));
    }

    @Bean
    public GroupedOpenApi usuariosApi() {
        // Limitamos el escaneo SOLO al paquete de tus controladores
        return GroupedOpenApi.builder()
                .group("usuarios")
                .packagesToScan("co.edu.usco.pw.spring_restful_swagger.controller")
                .build();
    }
}
