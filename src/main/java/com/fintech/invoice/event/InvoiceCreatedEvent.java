package com.fintech.invoice.event;

import com.fintech.invoice.entity.Invoice;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InvoiceCreatedEvent {
    private Invoice invoice;
}
