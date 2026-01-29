package com.fintech.invoice.service;

import com.fintech.invoice.dto.InvoiceItemDTO;
import com.fintech.invoice.dto.InvoiceRequest;
import com.fintech.invoice.entity.Invoice;
import com.fintech.invoice.event.InvoiceCreatedEvent;
import com.fintech.invoice.repository.InvoiceRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private InvoiceService invoiceService;

    @Test
    public void testCreateInvoice_Success() {
        // Arrange
        InvoiceRequest request = new InvoiceRequest();
        request.setCustomerName("John Doe");
        request.setCustomerPhone("1234567890");
        request.setDueDate(LocalDate.now().plusDays(7));
        request.setPaymentType("CASH");

        InvoiceItemDTO itemDto = new InvoiceItemDTO();
        itemDto.setProductName("Widget A");
        itemDto.setQuantity(2);
        itemDto.setPrice(new BigDecimal("100.00"));
        itemDto.setTax(new BigDecimal("10.00"));
        itemDto.setDiscount(new BigDecimal("5.00"));
        request.setItems(Collections.singletonList(itemDto));

        Invoice savedInvoice = new Invoice();
        savedInvoice.setId(1L);
        savedInvoice.setTotalAmount(new BigDecimal("205.00")); // (100*2) + 10 - 5 = 205

        when(invoiceRepository.save(any(Invoice.class))).thenReturn(savedInvoice);

        // Act
        Invoice result = invoiceService.createInvoice(request);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1L, result.getId());
        
        // Verify Repository was called
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
        
        // Verify Event was published
        verify(eventPublisher, times(1)).publishEvent(any(InvoiceCreatedEvent.class));
    }
}
