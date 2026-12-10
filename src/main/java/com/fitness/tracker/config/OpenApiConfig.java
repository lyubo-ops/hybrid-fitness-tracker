package com.fitness.tracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fitnessTrackerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Hybrid Fitness Tracker API")
                .version("1.0.0")
                .description("Strength and cardio tracking, nutrition (macro) logging, "
                        + "progress analytics and group class booking with concurrency protection."));
    }
}
