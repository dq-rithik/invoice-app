package com.fintech.invoice.service;

import com.fintech.invoice.dto.InvoiceItemDTO;
import com.fintech.invoice.dto.InvoiceRequest;
import com.fintech.invoice.entity.Invoice;
import com.fintech.invoice.entity.InvoiceItem;
import com.fintech.invoice.event.InvoiceCreatedEvent;
import com.fintech.invoice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Invoice createInvoice(InvoiceRequest request) {
        log.info("Creating invoice for customer: {}", request.getCustomerName());

        Invoice invoice = new Invoice();
        invoice.setCustomerName(request.getCustomerName());
        invoice.setCustomerPhone(request.getCustomerPhone());
        invoice.setDueDate(request.getDueDate());
        invoice.setPaymentType(request.getPaymentType());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (InvoiceItemDTO itemDto : request.getItems()) {
            InvoiceItem item = new InvoiceItem();
            item.setProductName(itemDto.getProductName());
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(itemDto.getPrice());
            item.setTax(itemDto.getTax() != null ? itemDto.getTax() : BigDecimal.ZERO);
            item.setDiscount(itemDto.getDiscount() != null ? itemDto.getDiscount() : BigDecimal.ZERO);

            // Calculate line total: (price * qty) + tax - discount
            BigDecimal lineTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    .add(item.getTax())
                    .subtract(item.getDiscount());
            
            totalAmount = totalAmount.add(lineTotal);
            invoice.addItem(item);
        }

        invoice.setTotalAmount(totalAmount);

        // Transactional save: if this fails, everything rolls back
        Invoice savedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice saved with ID: {}", savedInvoice.getId());

        // Publish event for parallel processing (async listeners)
        eventPublisher.publishEvent(new InvoiceCreatedEvent(savedInvoice));

        return savedInvoice;
    }
}
