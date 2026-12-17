package com.hcl.students.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Supply at least one field. Omit unchanged fields. Null values are invalid.",
        example = "{\"course\":\"Spring Boot\"}")
public class StudentPatch {
    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    public String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(min = 1, max = 254) @Email
    public String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    public String course;

    @JsonIgnore
    @AssertTrue(message = "provide at least one field")
    public boolean isAnyFieldPresent() {
        return name != null || email != null || course != null;
    }
}
