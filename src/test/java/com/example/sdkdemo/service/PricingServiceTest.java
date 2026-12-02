package com.example.sdkdemo.service;

import com.example.sdkdemo.model.OrderItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @InjectMocks
    private PricingService pricingService;

    @Test
    void applyDiscounts_nullPromoCode_returnsDiscountedSubtotal() {
        // When promoCode is null, should not throw NPE and should use zero discount
        BigDecimal subtotal = new BigDecimal("100.00");
        BigDecimal discountPercent = new BigDecimal("20");
        BigDecimal result = pricingService.applyDiscounts(subtotal, discountPercent, null);

        assertEquals(new BigDecimal("80.00"), result);
    }

    @Test
    void applyDiscounts_enterprise20_capsAt20Percent_whenProvidedDiscountIsLower() {
        // Enterprise20 should cap discount at max(provided, 20%). With 10% provided, effective = 20%
        BigDecimal subtotal = new BigDecimal("100.00");
        BigDecimal discountPercent = new BigDecimal("10");
        BigDecimal result = pricingService.applyDiscounts(subtotal, discountPercent, "ENTERPRISE20");

        // max(10, 20) = 20%, so 80.00 remaining
        assertEquals(new BigDecimal("80.00"), result);
    }

    @Test
    void applyDiscounts_enterprise20_keepsHigherDiscount_whenProvidedDiscountIsHigher() {
        // When provided discount is higher than 20%, Enterprise20 keeps the higher value
        BigDecimal subtotal = new BigDecimal("100.00");
        BigDecimal discountPercent = new BigDecimal("50");
        BigDecimal result = pricingService.applyDiscounts(subtotal, discountPercent, "ENTERPRISE20");

        // max(50, 20) = 50%, so 50.00 remaining
        assertEquals(new BigDecimal("50.00"), result);
    }

    @Test
    void applyDiscounts_noPromoCode_usesProvidedDiscount() {
        BigDecimal subtotal = new BigDecimal("200.00");
        BigDecimal discountPercent = new BigDecimal("10");
        BigDecimal result = pricingService.applyDiscounts(subtotal, discountPercent, "SAVE10");

        assertEquals(new BigDecimal("180.00"), result);
    }

    @Test
    void applyDiscounts_emptyPromoCode_usesProvidedDiscount() {
        BigDecimal subtotal = new BigDecimal("100.00");
        BigDecimal discountPercent = new BigDecimal("30");
        BigDecimal result = pricingService.applyDiscounts(subtotal, discountPercent, "");

        assertEquals(new BigDecimal("70.00"), result);
    }

    @Test
    void applyDiscounts_nullDiscountPercent_defaultsToZero() {
        BigDecimal subtotal = new BigDecimal("100.00");
        BigDecimal result = pricingService.applyDiscounts(subtotal, null, "ENTERPRISE20");

        assertEquals(new BigDecimal("80.00"), result);
    }

    @Test
    void calculateSubtotal_emptyItems_returnsZero() {
        List<OrderItem> items = Arrays.asList();
        BigDecimal result = pricingService.calculateSubtotal(items);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateSubtotal_withItems_returnsSum() {
        List<OrderItem> items = Arrays.asList(
                createOrderItem(new BigDecimal("50.00")),
                createOrderItem(new BigDecimal("30.00"))
        );
        BigDecimal result = pricingService.calculateSubtotal(items);
        assertEquals(new BigDecimal("80.00"), result);
    }

    private OrderItem createOrderItem(BigDecimal lineTotal) {
        OrderItem item = new OrderItem();
        item.setLineTotal(lineTotal);
        return item;
    }
}