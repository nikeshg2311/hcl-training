package com.hcl.jfs27.ticket;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@OpenAPIDefinition(info = @Info(title = "JFS-27 IT Helpdesk API", version = "1.0",
        description = "Create tickets, follow public comments and inspect service settings. Data is stored using Spring Data JPA."))
@SpringBootApplication
@ConfigurationPropertiesScan
public class TicketServiceApplication {

    // Java inline regex flags are not portable to OpenAPI clients.
    @Bean
    OpenApiCustomizer documentPatchConstraints() {
        return api -> {
            Schema<?> patch = api.getComponents().getSchemas().get("TicketUpdateRequest");
            var fields = patch.getProperties();
            fields.get("description").setPattern("\\S");
            // The status enum already lists the canonical values.
            fields.get("status").setPattern(null);
        };
    }

    public static void main(String[] args) {

        SpringApplication.run(
                TicketServiceApplication.class, args);

    }
}
