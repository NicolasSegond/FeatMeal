package com.fitmeal.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI fitMealOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("FitMeal API")
                        .version("v1")
                        .description("Armoire, plats générés par IA, liste de courses et suivi sportif."));
    }
}
