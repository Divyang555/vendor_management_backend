package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vendor_management.dto.VendorInvoiceRequest;
import vendor_management.dto.VendorInvoiceResponse;
import vendor_management.dto.VendorInvoiceViewResponse;
import vendor_management.entity.Invoice;
import vendor_management.entity.Payment;
import vendor_management.entity.PurchaseOrder;
import vendor_management.repository.InvoiceRepository;
import vendor_management.repository.PaymentRepository;
import vendor_management.repository.PurchaseOrderRepository;
import vendor_management.security.SecurityService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.net.MalformedURLException;
import java.util.List;
import java.util.Optional;

@Service
public class VendorInvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private FileStorageService fileStorageService;

    public VendorInvoiceResponse createInvoice(
            VendorInvoiceRequest request,
            MultipartFile invoiceFile) {

        // Purchase Order Validation
        PurchaseOrder purchaseOrder =
                purchaseOrderRepository.findById(
                                request.getPurchaseOrderId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Purchase Order Not Found"));

        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(purchaseOrder.getVendor() != null ? purchaseOrder.getVendor().getId() : null);

        // Purchase Order Status Validation
        if (!purchaseOrder.getStatus()
                .equalsIgnoreCase("APPROVED")) {

            throw new RuntimeException(
                    "Purchase Order is not Approved.");
        }

        // Duplicate Invoice Validation
        if (invoiceRepository.existsByPurchaseOrderId(
                request.getPurchaseOrderId())) {

            throw new RuntimeException(
                    "Invoice already exists for this Purchase Order.");
        }

        // Amount Validation
        if (request.getAmount() >
                purchaseOrder.getGrandTotal()) {

            throw new RuntimeException(
                    "Invoice Amount cannot exceed Purchase Order Amount.");
        }

        // Store Invoice PDF safely through FileStorageService
        String storedFileUrl = fileStorageService.storeInvoiceFile(invoiceFile);

        // Create Invoice
        Invoice invoice =
                new Invoice();

        invoice.setInvoiceNumber(
                request.getInvoiceNumber());

        invoice.setInvoiceDate(
                request.getInvoiceDate());

        invoice.setDueDate(
                request.getDueDate());

        invoice.setAmount(
                request.getAmount());

        invoice.setRemarks(
                request.getRemarks());

        invoice.setStatus(
                "PENDING_REVIEW");

        invoice.setActive(
                true);

        invoice.setCreatedDate(
                LocalDate.now());

        invoice.setVendor(
                purchaseOrder.getVendor());

        invoice.setPurchaseOrder(
                purchaseOrder);

        // Save PDF Path
        invoice.setInvoiceFileUrl(storedFileUrl);

            // Save Invoice
            Invoice savedInvoice =
                    invoiceRepository.save(invoice);

            // Response
            VendorInvoiceResponse response =
                    new VendorInvoiceResponse();

            response.setId(
                    savedInvoice.getId());

            response.setInvoiceNumber(
                    savedInvoice.getInvoiceNumber());

            response.setPoNumber(
                    purchaseOrder.getPoNumber());

            response.setVendorName(
                    purchaseOrder.getVendor()
                            .getVendorName());

            response.setAmount(
                    savedInvoice.getAmount());

            response.setStatus(
                    savedInvoice.getStatus());

            response.setPdfUrl(
                    savedInvoice.getInvoiceFileUrl());

            return response;
    }

    public ResponseEntity<Resource> downloadInvoice(Long id) throws java.io.FileNotFoundException {

        Invoice invoice =
                invoiceRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Invoice Not Found"));

        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(invoice.getVendor() != null ? invoice.getVendor().getId() : null);

        if (invoice.getInvoiceFileUrl() == null ||
                invoice.getInvoiceFileUrl().isBlank()) {

            throw new java.io.FileNotFoundException("Invoice PDF not available for invoice id: " + id);
        }

        Resource resource = fileStorageService.loadAsResource(invoice.getInvoiceFileUrl());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition
                                .attachment()
                                .filename(resource.getFilename())
                                .build()
                                .toString()
                )
                .body(resource);
    }

    public VendorInvoiceViewResponse
    viewInvoice(Long purchaseOrderId){

        PurchaseOrder purchaseOrder =
                purchaseOrderRepository
                        .findById(purchaseOrderId)
                        .orElseThrow(()->
                                new RuntimeException(
                                        "Purchase Order Not Found"));

        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(purchaseOrder.getVendor() != null ? purchaseOrder.getVendor().getId() : null);

        Invoice invoice =
                invoiceRepository
                        .findByPurchaseOrderId(
                                purchaseOrderId)
                        .orElseThrow(()->
                                new RuntimeException(
                                        "Invoice Not Found"));

        VendorInvoiceViewResponse response =
                new VendorInvoiceViewResponse();

        response.setId(
                invoice.getId());

        response.setInvoiceNumber(
                invoice.getInvoiceNumber());

        response.setInvoiceDate(
                invoice.getInvoiceDate());

        response.setDueDate(
                invoice.getDueDate());

        response.setAmount(
                invoice.getAmount());

        response.setRemarks(
                invoice.getRemarks());

        response.setStatus(
                invoice.getStatus());

        response.setPdfUrl(
                invoice.getInvoiceFileUrl());

        response.setPoNumber(
                purchaseOrder.getPoNumber());

        response.setOrderDate(
                purchaseOrder.getOrderDate());

        response.setExpectedDeliveryDate(
                purchaseOrder.getExpectedDeliveryDate());

        response.setPaymentTerms(
                purchaseOrder.getPaymentTerms());

        response.setVendorName(
                purchaseOrder.getVendor()
                        .getVendorName());

        response.setBillingAddress(
                purchaseOrder.getBillingAddress());

        response.setDeliveryAddress(
                purchaseOrder.getDeliveryAddress());

        response.setSubTotal(
                purchaseOrder.getSubTotal());

        response.setTaxAmount(
                purchaseOrder.getTaxAmount());

        response.setGrandTotal(
                purchaseOrder.getGrandTotal());

        if (purchaseOrder.getEmployee() != null) {

            response.setEmployeeName(
                    purchaseOrder.getEmployee().getFirstName()
                            + " "
                            + purchaseOrder.getEmployee().getLastName()
            );

        }

        return response;
    }

    public VendorInvoiceResponse updateInvoice(
            Long invoiceId,
            VendorInvoiceRequest request,
            MultipartFile invoiceFile) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new RuntimeException("Invoice Not Found"));

        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(invoice.getVendor() != null ? invoice.getVendor().getId() : null);

        if (!invoice.getStatus().equalsIgnoreCase("REJECTED")) {
            throw new RuntimeException(
                    "Only Rejected Invoice can be edited.");
        }

        PurchaseOrder purchaseOrder = invoice.getPurchaseOrder();

        if (request.getAmount() > purchaseOrder.getGrandTotal()) {
            throw new RuntimeException(
                    "Invoice Amount cannot exceed Purchase Order Amount.");
        }

        // Replace PDF if new file uploaded
        if (invoiceFile != null && !invoiceFile.isEmpty()) {
            String oldFileUrl = invoice.getInvoiceFileUrl();
            String storedFileUrl = fileStorageService.storeInvoiceFile(invoiceFile);
            invoice.setInvoiceFileUrl(storedFileUrl);

            // Delete previous file ONLY after new file has been safely validated and stored
            if (oldFileUrl != null && !oldFileUrl.equals(storedFileUrl)) {
                fileStorageService.deleteFile(oldFileUrl);
            }
        }

        invoice.setInvoiceDate(request.getInvoiceDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setAmount(request.getAmount());
        invoice.setRemarks(request.getRemarks());

        // Again send to Admin Review
        invoice.setStatus("PENDING_REVIEW");

        Invoice updatedInvoice =
                invoiceRepository.save(invoice);

        VendorInvoiceResponse response =
                new VendorInvoiceResponse();

        response.setId(updatedInvoice.getId());
        response.setInvoiceNumber(updatedInvoice.getInvoiceNumber());
        response.setPoNumber(purchaseOrder.getPoNumber());
        response.setVendorName(
                purchaseOrder.getVendor().getVendorName());
        response.setAmount(updatedInvoice.getAmount());
        response.setStatus(updatedInvoice.getStatus());
        response.setPdfUrl(updatedInvoice.getInvoiceFileUrl());

        return response;
    }

    public List<VendorInvoiceResponse> getMyInvoices(Long vendorId) {
        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(vendorId);

        List<Invoice> invoices =
                invoiceRepository.findByVendorId(vendorId);

        return invoices.stream().map(invoice -> {

            PurchaseOrder po = invoice.getPurchaseOrder();

            VendorInvoiceResponse response =
                    new VendorInvoiceResponse();

            response.setId(invoice.getId());
            response.setInvoiceNumber(invoice.getInvoiceNumber());
            response.setPoNumber(po.getPoNumber());
            response.setVendorName(po.getVendor().getVendorName());

            if (po.getEmployee() != null) {
                response.setEmployeeName(
                        po.getEmployee().getFirstName()
                                + " "
                                + po.getEmployee().getLastName()
                );
            }

            response.setAmount(invoice.getAmount());

            response.setStatus(invoice.getStatus());

            response.setInvoiceDate(invoice.getInvoiceDate());

            response.setDueDate(invoice.getDueDate());

            List<Payment> payments =
                    paymentRepository.findByInvoiceId(invoice.getId());

            if (!payments.isEmpty()) {

                response.setPaymentStatus(
                        payments.get(0).getStatus()
                );

            } else {

                response.setPaymentStatus("PENDING");

            }

            return response;

        }).toList();
    }

    public VendorInvoiceViewResponse viewInvoiceByInvoiceId(Long invoiceId) {

        Invoice invoice =
                invoiceRepository
                        .findById(invoiceId)
                        .orElseThrow(() ->
                                new RuntimeException("Invoice Not Found"));

        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(invoice.getVendor() != null ? invoice.getVendor().getId() : null);

        PurchaseOrder purchaseOrder =
                invoice.getPurchaseOrder();

        VendorInvoiceViewResponse response =
                new VendorInvoiceViewResponse();

        // Invoice Details
        response.setId(invoice.getId());

        response.setInvoiceNumber(
                invoice.getInvoiceNumber());

        response.setInvoiceDate(
                invoice.getInvoiceDate());

        response.setDueDate(
                invoice.getDueDate());

        response.setAmount(
                invoice.getAmount());

        response.setRemarks(
                invoice.getRemarks());

        response.setStatus(
                invoice.getStatus());

        response.setPdfUrl(
                invoice.getInvoiceFileUrl());

        // Purchase Order Details
        response.setPoNumber(
                purchaseOrder.getPoNumber());

        response.setOrderDate(
                purchaseOrder.getOrderDate());

        response.setExpectedDeliveryDate(
                purchaseOrder.getExpectedDeliveryDate());

        response.setPaymentTerms(
                purchaseOrder.getPaymentTerms());

        // Vendor Details
        response.setVendorName(
                purchaseOrder.getVendor().getVendorName());

        // Employee Details
        if (purchaseOrder.getEmployee() != null) {

            response.setEmployeeName(
                    purchaseOrder.getEmployee().getFirstName()
                            + " "
                            + purchaseOrder.getEmployee().getLastName());

            // Agar DTO me employeeCode hai to ye bhi set karo
            response.setEmployeeCode(
                    purchaseOrder.getEmployee().getEmployeeCode());
        }

        // Address Details
        response.setBillingAddress(
                purchaseOrder.getBillingAddress());

        response.setDeliveryAddress(
                purchaseOrder.getDeliveryAddress());

        // Amount Details
        response.setSubTotal(
                purchaseOrder.getSubTotal());

        response.setTaxAmount(
                purchaseOrder.getTaxAmount());

        response.setGrandTotal(
                purchaseOrder.getGrandTotal());

        // Payment Status
        List<Payment> payments =
                paymentRepository.findByInvoiceId(invoice.getId());

        if (!payments.isEmpty()) {

            response.setPaymentStatus(
                    payments.get(0).getStatus());

        } else {

            response.setPaymentStatus("PENDING");
        }

        return response;
    }


}
