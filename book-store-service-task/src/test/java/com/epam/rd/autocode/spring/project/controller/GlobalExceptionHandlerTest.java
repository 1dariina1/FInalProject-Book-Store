package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @RestController
    static class TestController {

        @GetMapping("/test/notfound")
        void notFound() { throw new NotFoundException("not found"); }

        @GetMapping("/test/exists")
        void exists() { throw new AlreadyExistException("already exists"); }

        @GetMapping("/test/pwmismatch")
        void pwMismatch() { throw new PasswordNotMatchesException("passwords don't match"); }

        @GetMapping("/test/book-deps")
        void bookDeps() {
            throw new BookHasDependenciesException("Book has dependencies",
                    List.of(Map.of("orderId", 1L, "clientEmail", "c@test.com", "orderDate", "2024-01-01")));
        }

        @GetMapping("/test/emp-deps")
        void empDeps() {
            throw new EmployeeHasDependenciesException("Employee has dependencies",
                    List.of(Map.of("orderId", 1L, "orderDate", "2024-01-01", "clientEmail", "c@test.com")));
        }

        @GetMapping("/test/data-integrity")
        void dataIntegrity() { throw new DataIntegrityViolationException("fk constraint"); }

        @GetMapping("/test/illegal-arg")
        void illegalArg() { throw new IllegalArgumentException("invalid argument"); }

        @GetMapping("/test/bad-credentials")
        void badCredentials() { throw new BadCredentialsException("bad creds"); }

        @PostMapping("/test/validate")
        void validate(@RequestBody @jakarta.validation.Valid EmployeeDTO dto) {}
    }

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void notFound_returns404WithMessage() throws Exception {
        mockMvc.perform(get("/test/notfound"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("not found"));
    }

    @Test
    void alreadyExists_returns409WithMessage() throws Exception {
        mockMvc.perform(get("/test/exists"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("already exists"));
    }

    @Test
    void passwordMismatch_returns400WithMessage() throws Exception {
        mockMvc.perform(get("/test/pwmismatch"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("passwords don't match"));
    }

    @Test
    void bookDependencies_returns409WithDependencies() throws Exception {
        mockMvc.perform(get("/test/book-deps"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book has dependencies"))
                .andExpect(jsonPath("$.dependencies").isArray())
                .andExpect(jsonPath("$.dependencies", hasSize(1)))
                .andExpect(jsonPath("$.dependencies[0].orderId").value(1));
    }

    @Test
    void employeeDependencies_returns409WithDependencies() throws Exception {
        mockMvc.perform(get("/test/emp-deps"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Employee has dependencies"))
                .andExpect(jsonPath("$.dependencies").isArray())
                .andExpect(jsonPath("$.dependencies", hasSize(1)))
                .andExpect(jsonPath("$.dependencies[0].clientEmail").value("c@test.com"));
    }

    @Test
    void dataIntegrityViolation_returns409WithMessage() throws Exception {
        mockMvc.perform(get("/test/data-integrity"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete: this record is referenced by existing data"));
    }

    @Test
    void illegalArgument_returns400WithMessage() throws Exception {
        mockMvc.perform(get("/test/illegal-arg"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("invalid argument"));
    }

    @Test
    void badCredentials_returns401WithMessage() throws Exception {
        mockMvc.perform(get("/test/bad-credentials"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void validationFailed_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors").isMap())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }
}
