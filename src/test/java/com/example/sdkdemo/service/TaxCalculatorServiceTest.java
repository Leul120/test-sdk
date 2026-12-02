package com.example.sdkdemo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class TaxCalculatorServiceTest {

    @InjectMocks
    private TaxCalculatorService taxCalculatorService;

    @Test
    void calculateTax_nullShippingRegion_returnsDefaultRate() {
        // Given: null shippingRegion triggers the exact NPE from the stack trace
        BigDecimal taxableAmount = new BigDecimal("100.00");

        // When: calculateTax with null shippingRegion (the failing case)
        BigDecimal tax = taxCalculatorService.calculateTax(taxableAmount, null);

        // Then: should not throw NPE and use default rate (0.0500)
        assertNotNull(tax, "Tax should not be null");
        BigDecimal expectedTax = taxableAmount.multiply(new BigDecimal("0.0500")).setScale(2, BigDecimal.ROUND_HALF_UP);
        assertEquals(expectedTax, tax, "Should use default tax rate when shippingRegion is null");
    }

    @Test
    void calculateTax_nullShippingRegion_doesNotThrowNPE() {
        // Given
        BigDecimal amount = new BigDecimal("50.00");

        // When & Then: must not throw NullPointerException
        try {
            taxCalculatorService.calculateTax(amount, null);
            // If we get here, no NPE was thrown - test passes
        } catch (NullPointerException e) {
            throw new AssertionError("NullPointerException thrown - fix not working!", e);
        }
    }
}