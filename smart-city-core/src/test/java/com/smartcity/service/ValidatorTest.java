package com.smartcity.service;

import com.smartcity.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidatorTest {

    @Test
    void acceptsValidCitizenFields() {
        assertThatCode(() ->
                Validator.validateCitizenFields("Aarav Sharma", "aarav@example.com", "9876543210", "12 MG Road")
        ).doesNotThrowAnyException();
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> Validator.requireNonBlank("   ", "Name"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Name");
    }

    @Test
    void rejectsInvalidEmail() {
        assertThatThrownBy(() -> Validator.requireEmail("not-an-email"))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsShortPhone() {
        assertThatThrownBy(() -> Validator.requirePhone("12345"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("10 digits");
    }

    @Test
    void rejectsAlphabeticPhone() {
        assertThatThrownBy(() -> Validator.requirePhone("98765abcde"))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void acceptsRatings1To5AndRejectsOutOfRange() {
        assertThatCode(() -> Validator.requireRating(1)).doesNotThrowAnyException();
        assertThatCode(() -> Validator.requireRating(5)).doesNotThrowAnyException();
        assertThatThrownBy(() -> Validator.requireRating(0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> Validator.requireRating(6)).isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsNonPositiveId() {
        assertThatThrownBy(() -> Validator.requirePositiveId(0, "Citizen ID"))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> Validator.requirePositiveId(-5, "Complaint ID"))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsNullAddress() {
        assertThatThrownBy(() ->
                Validator.validateCitizenFields("Aarav", "aarav@example.com", "9876543210", null)
        ).isInstanceOf(ValidationException.class);
    }
}
