package com.example.social.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI socialNetworkingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Social Networking & Community Platform API")
                        .version("1.0.0")
                        .description("REST API for users, posts, follows, likes, comments, feed, summary, and popular posts."))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")));
    }
}
