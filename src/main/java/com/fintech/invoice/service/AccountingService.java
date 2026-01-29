package com.fintech.invoice.service;

import com.fintech.invoice.entity.Invoice;
import com.fintech.invoice.entity.Ledger;
import com.fintech.invoice.event.InvoiceCreatedEvent;
import com.fintech.invoice.repository.LedgerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountingService {

    private final LedgerRepository ledgerRepository;

    @Async
    @EventListener
    public void handleInvoiceCreated(InvoiceCreatedEvent event) {
        Invoice invoice = event.getInvoice();
        log.info("Processing ledger entry for invoice: {}", invoice.getId());

        try {
            // Simulate processing time
            Thread.sleep(100); 

            Ledger ledger = new Ledger();
            ledger.setInvoiceId(invoice.getId());
            ledger.setAmount(invoice.getTotalAmount());
            ledger.setType(invoice.getPaymentType());
            ledger.setStatus("PROCESSED");

            ledgerRepository.save(ledger);
            log.info("Ledger updated successfully for invoice: {}", invoice.getId());

        }
        catch (Exception e) {
            log.error("Error processing ledger for invoice: {}", invoice.getId(), e);
        }
    }
}
