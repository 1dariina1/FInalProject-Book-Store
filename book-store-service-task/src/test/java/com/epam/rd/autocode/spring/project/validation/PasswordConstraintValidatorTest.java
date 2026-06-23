package com.epam.rd.autocode.spring.project.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordConstraintValidatorTest {

    private PasswordConstraintValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new PasswordConstraintValidator();
        context = Mockito.mock(ConstraintValidatorContext.class);
    }

    @Test
    void nullPassword_isInvalid() {
        assertFalse(validator.isValid(null, context));
    }

    @Test
    void blankPassword_isInvalid() {
        assertFalse(validator.isValid("   ", context));
    }

    @Test
    void passwordNotMatchingPattern_isInvalid() {
        assertFalse(validator.isValid("weak", context));
    }

    @Test
    void strongPassword_isValid() {
        assertTrue(validator.isValid("Password1!", context));
    }
}
