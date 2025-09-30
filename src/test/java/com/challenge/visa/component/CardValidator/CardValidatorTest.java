package com.challenge.visa.component.CardValidator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardValidatorTest {

    private final CardValidator validator = new CardValidator();

    @Test
    void validatePan_shouldAcceptValidPan() {
        // Valid VISA PAN (passes Luhn)
        assertDoesNotThrow(() -> validator.validatePan("4539578763621486"));
    }

    @Test
    void validatePan_shouldRejectInvalidPan() {
        // Invalid PAN (fails Luhn)
        assertThrows(IllegalArgumentException.class, () -> validator.validatePan("1234567890123456"));
    }

    @Test
    void detectBrand_shouldDetectVisa() {
        assertEquals("VISA", CardValidator.detectBrand("4539578763621486"));
    }

    @Test
    void detectBrand_shouldDetectMastercard() {
        assertEquals("MASTERCARD", CardValidator.detectBrand("5105105105105100"));
    }

    @Test
    void detectBrand_shouldDetectAmex() {
        assertEquals("AMEX", CardValidator.detectBrand("371449635398431"));
    }

    @Test
    void detectBrand_shouldReturnUnknown() {
        assertEquals("UNKNOWN", CardValidator.detectBrand("6011000990139424"));
    }

}