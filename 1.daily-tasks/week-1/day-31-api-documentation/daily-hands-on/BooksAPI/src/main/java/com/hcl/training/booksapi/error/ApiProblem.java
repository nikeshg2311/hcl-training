package com.hcl.training.booksapi.error;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** OpenAPI view of the ProblemDetail returned by ApiExceptionHandler. */
@Schema(description = "HTTP problem with field errors for invalid input")
public record ApiProblem(int status, String title, String detail,
                         List<ApiExceptionHandler.FieldError> errors) {}
