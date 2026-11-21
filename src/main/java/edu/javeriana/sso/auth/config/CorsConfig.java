package edu.javeriana.sso.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** La SPA (10.43.98.208) hace login contra NGINX (10.43.98.199): origen distinto, así que el preflight debe responder. */
@Configuration
public class CorsConfig {
    @Bean
    WebMvcConfigurer cors(@Value("${auth.cors.origenes}") String origenes) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOriginPatterns(origenes.split(","))
                        .allowedMethods("POST", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
