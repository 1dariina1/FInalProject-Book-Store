package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.validation.ValidPassword;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {

    @NotBlank(message = "{validation.email.required}")
    @Email(message = "{validation.email.invalid}")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @NotBlank(message = "{validation.name.required}")
    private String name;

    @Pattern(regexp = "^\\+?[\\d\\s\\-\\(\\)]{7,20}$", message = "{validation.phone.invalid}")
    private String phone;
    private LocalDate birthDate;
}
