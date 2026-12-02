package com.shopflow.checkout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhoneValidatorTest {

    @Test
    void accepts_ten_digit_mobile_numbers() {
        assertTrue(PhoneValidator.isValid("9876543210"));
        assertTrue(PhoneValidator.isValid("6123456789"));
    }

    @Test
    void rejects_everything_else() {
        assertFalse(PhoneValidator.isValid("5876543210"));
        assertFalse(PhoneValidator.isValid("98765"));
        assertFalse(PhoneValidator.isValid("+91 9876543210"));
    }
}
