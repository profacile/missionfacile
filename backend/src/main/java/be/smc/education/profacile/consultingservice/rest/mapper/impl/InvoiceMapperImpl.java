package be.smc.education.profacile.consultingservice.rest.mapper.impl;


import be.smc.education.profacile.consultingservice.core.dto.request.CreateInvoiceRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateInvoiceRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.InvoiceResponse;
import be.smc.education.profacile.consultingservice.core.entity.Invoice;
import be.smc.education.profacile.consultingservice.rest.mapper.InvoiceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InvoiceMapperImpl implements InvoiceMapper {

    @Override
    public Invoice toEntity(CreateInvoiceRequest request) {
        return Invoice.builder()
                .invoiceDate(request.getInvoiceDate())
                .dueDate(request.getDueDate())
                .periodStart(request.getPeriodStart())
                .periodEnd(request.getPeriodEnd())
                .notes(request.getNotes())
                .terms(request.getTerms())
                .consultantAddress(request.getConsultantAddress())
                .consultantVatNumber(request.getConsultantVatNumber())
                .companyAddress(request.getCompanyAddress())
                .companyVatNumber(request.getCompanyVatNumber())
                .build();
    }

    @Override
    public Invoice updateEntity(Invoice existingInvoice, UpdateInvoiceRequest request) {
        if (request.getInvoiceDate() != null) {
            existingInvoice.setInvoiceDate(request.getInvoiceDate());
        }
        if (request.getDueDate() != null) {
            existingInvoice.setDueDate(request.getDueDate());
        }
        if (request.getPeriodStart() != null) {
            existingInvoice.setPeriodStart(request.getPeriodStart());
        }
        if (request.getPeriodEnd() != null) {
            existingInvoice.setPeriodEnd(request.getPeriodEnd());
        }
        if (request.getNotes() != null) {
            existingInvoice.setNotes(request.getNotes());
        }
        if (request.getTerms() != null) {
            existingInvoice.setTerms(request.getTerms());
        }
        if (request.getConsultantAddress() != null) {
            existingInvoice.setConsultantAddress(request.getConsultantAddress());
        }
        if (request.getConsultantVatNumber() != null) {
            existingInvoice.setConsultantVatNumber(request.getConsultantVatNumber());
        }
        if (request.getCompanyAddress() != null) {
            existingInvoice.setCompanyAddress(request.getCompanyAddress());
        }
        if (request.getCompanyVatNumber() != null) {
            existingInvoice.setCompanyVatNumber(request.getCompanyVatNumber());
        }
        return existingInvoice;
    }

    @Override
    public InvoiceResponse toResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .contractId(invoice.getContract() != null ? invoice.getContract().getId() : null)
                .timesheetId(invoice.getTimesheet() != null ? invoice.getTimesheet().getId() : null)
                .consultantId(invoice.getConsultantId())
                .consultantName(invoice.getConsultantName())
                .companyId(invoice.getCompanyId())
                .companyName(invoice.getCompanyName())
                .invoiceDate(invoice.getInvoiceDate())
                .dueDate(invoice.getDueDate())
                .periodStart(invoice.getPeriodStart())
                .periodEnd(invoice.getPeriodEnd())
                .status(invoice.getStatus())
                .subtotal(invoice.getSubtotal())
                .taxAmount(invoice.getTaxAmount())
                .taxRate(invoice.getTaxRate())
                .totalAmount(invoice.getTotalAmount())
                .paidAmount(invoice.getPaidAmount())
                .currency(invoice.getCurrency())
                .lineItemCount(invoice.getLineItems() != null ? invoice.getLineItems().size() : 0)
                .consultantAddress(invoice.getConsultantAddress())
                .consultantVatNumber(invoice.getConsultantVatNumber())
                .companyAddress(invoice.getCompanyAddress())
                .companyVatNumber(invoice.getCompanyVatNumber())
                .paymentMethod(invoice.getPaymentMethod())
                .paymentReference(invoice.getPaymentReference())
                .paidAt(invoice.getPaidAt())
                .notes(invoice.getNotes())
                .terms(invoice.getTerms())
                .sentAt(invoice.getSentAt())
                .sentToEmail(invoice.getSentToEmail())
                .pdfUrl(invoice.getPdfUrl())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .isOverdue(invoice.isOverdue())
                .daysOverdue(invoice.getDaysOverdue())
                .build();
    }

    @Override
    public List<InvoiceResponse> toResponseList(List<Invoice> invoices) {
        return invoices.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}