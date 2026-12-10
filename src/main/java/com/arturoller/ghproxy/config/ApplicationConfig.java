package com.arturoller.ghproxy.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    @Bean
    public OpenAPI ghProxyOpenApi() {
        return new OpenAPI().info(new Info()
                .title("GitHub Proxy API")
                .version("1.0")
                .description("""
                        GitHub Proxy API: repos.""")
                .contact(new Contact()
                        .name("GitHub Proxy")
                        .url("https://github.com/arturoller/ghproxy")));
    }
}
