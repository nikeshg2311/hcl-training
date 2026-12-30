package com.hcl.training.booksapi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(title = "Books API", version = "1.0",
        description = "Manage books and browse authors. Data is stored using Spring Data JPA."))
@SpringBootApplication
public class BooksApiApplication {

    // Java inline regex flags are not portable to OpenAPI clients.
    @Bean
    OpenApiCustomizer documentPatchConstraints() {
        return api -> {
            Schema<?> patch = api.getComponents().getSchemas().get("BookPatchRequest");
            var fields = patch.getProperties();
            fields.get("title").setPattern("\\S");
            fields.get("author").setPattern("\\S");
        };
    }

    public static void main(String[] args) {
        SpringApplication.run(BooksApiApplication.class, args);
    }
}
