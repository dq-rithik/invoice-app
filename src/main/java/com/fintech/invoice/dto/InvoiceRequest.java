package com.fintech.invoice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class InvoiceRequest {
    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Customer phone is required")
    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be 10 digits")
    private String customerPhone;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    @NotBlank(message = "Payment type is required")
    @Pattern(regexp = "^(CASH|CREDIT CARD|DEBIT CARD|UPI)$", message = "Payment type must be CASH, UPI, CREDIT CARD or DEBIT CARD")
    private String paymentType;

    @NotEmpty(message = "Invoice must contain at least one item")
    private List<InvoiceItemDTO> items;
}
