package be.smc.education.profacile.consultingservice.rest.mapper;


import be.smc.education.profacile.consultingservice.core.dto.request.CreateInvoiceRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateInvoiceRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.InvoiceResponse;
import be.smc.education.profacile.consultingservice.core.entity.Invoice;

import java.util.List;

/**
 * Mapper interface for Invoice entity
 */
public interface InvoiceMapper {

    /**
     * Convert CreateInvoiceRequest to Invoice entity
     */
    Invoice toEntity(CreateInvoiceRequest request);

    /**
     * Update existing Invoice entity with UpdateInvoiceRequest data
     */
    Invoice updateEntity(Invoice existingInvoice, UpdateInvoiceRequest request);

    /**
     * Convert Invoice entity to InvoiceResponse
     */
    InvoiceResponse toResponse(Invoice invoice);

    /**
     * Convert list of Invoice entities to list of InvoiceResponse
     */
    List<InvoiceResponse> toResponseList(List<Invoice> invoices);
}