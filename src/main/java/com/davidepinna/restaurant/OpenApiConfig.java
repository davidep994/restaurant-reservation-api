package com.davidepinna.restaurant;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Reservation API")
                        .description("REST API for restaurant table reservations: book tables, check availability, filter by date.")
                        .version("1.0.0"));
    }
}