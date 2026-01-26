package com.newsaggregator.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI newsAggregatorOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("News Aggregator API")
                        .description("Hackathon Backend API for News Personalization")
                        .version("v1.0"));
    }
}
