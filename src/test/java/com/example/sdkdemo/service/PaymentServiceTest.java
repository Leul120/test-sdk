package com.example.sdkdemo.service;

import com.example.sdkdemo.dto.PaymentRequest;
import com.example.sdkdemo.exception.BusinessException;
import com.example.sdkdemo.model.Invoice;
import com.example.sdkdemo.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * Regression test for PaymentService NPE fix.
 * Ensures null/empty paymentMethod throws BusinessException instead of NPE.
 */
@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void processPayment_shouldThrowBusinessException_whenPaymentMethodIsNull() {
        // Arrange
        PaymentRequest request = PaymentRequest.builder()
                .invoiceId(1L)
                .amount(BigDecimal.valueOf(100))
                .paymentMethod(null)
                .actorEmail("test@example.com")
                .build();

        Invoice invoice = Invoice.builder()
                .id(1L)
                .invoiceNumber("INV-001")
                .status("PENDING")
                .totalAmount(BigDecimal.valueOf(100))
                .paidAt(null)
                .orderId(1L)
                .build();

        when(invoiceRepository.findById(1L)).thenReturn(java.util.Optional.of(invoice));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            paymentService.processPayment(request);
        });

        assert ex.getMessage().contains("Payment method must not be null or empty");
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void processPayment_shouldThrowBusinessException_whenPaymentMethodIsEmpty() {
        // Arrange
        PaymentRequest request = PaymentRequest.builder()
                .invoiceId(1L)
                .amount(BigDecimal.valueOf(100))
                .paymentMethod("")
                .actorEmail("test@example.com")
                .build();

        Invoice invoice = Invoice.builder()
                .id(1L)
                .invoiceNumber("INV-001")
                .status("PENDING")
                .totalAmount(BigDecimal.valueOf(100))
                .paidAt(null)
                .orderId(1L)
                .build();

        when(invoiceRepository.findById(1L)).thenReturn(java.util.Optional.of(invoice));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            paymentService.processPayment(request);
        });

        assert ex.getMessage().contains("Payment method must not be null or empty");
        verify(invoiceRepository, never()).save(any());
    }
}