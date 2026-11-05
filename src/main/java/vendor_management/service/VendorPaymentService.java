package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import vendor_management.dto.VendorPaymentResponse;
import vendor_management.dto.VendorPaymentViewResponse;
import vendor_management.entity.Invoice;
import vendor_management.entity.Payment;
import vendor_management.entity.PurchaseOrder;
import vendor_management.repository.PaymentRepository;
import vendor_management.security.SecurityService;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class VendorPaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private FileStorageService fileStorageService;

    public List<VendorPaymentResponse> getMyPayments(Long vendorId) {
        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(vendorId);

        List<Payment> payments =
                paymentRepository.findByVendorId(vendorId);

        return payments.stream().map(payment -> {

            Invoice invoice = payment.getInvoice();

            PurchaseOrder purchaseOrder =
                    invoice.getPurchaseOrder();

            VendorPaymentResponse response =
                    new VendorPaymentResponse();

            response.setId(
                    payment.getId());

            response.setPaymentNumber(
                    payment.getPaymentNumber());

            response.setInvoiceNumber(
                    invoice.getInvoiceNumber());

            response.setPoNumber(
                    purchaseOrder.getPoNumber());

            response.setVendorName(
                    purchaseOrder.getVendor().getVendorName());

            if (purchaseOrder.getEmployee() != null) {

                response.setEmployeeName(
                        purchaseOrder.getEmployee().getFirstName()
                                + " "
                                + purchaseOrder.getEmployee().getLastName());
            }

            response.setPaymentDate(
                    payment.getPaymentDate());

            response.setAmount(
                    payment.getAmount());

            response.setPaymentMethod(
                    payment.getPaymentMethod());

            response.setReferenceNumber(
                    payment.getReferenceNumber());

            response.setPaymentStatus(
                    payment.getStatus());

            response.setInvoiceStatus(
                    invoice.getStatus());

            return response;

        }).toList();
    }

    public VendorPaymentViewResponse viewPayment(Long paymentId) {

        Payment payment =
                paymentRepository
                        .findById(paymentId)
                        .orElseThrow(() ->
                                new RuntimeException("Payment Not Found"));

        // Enforce backend vendor ownership authorization
        Long vendorId = payment.getVendor() != null ? payment.getVendor().getId() : null;
        securityService.validateVendorAccess(vendorId);

        Invoice invoice =
                payment.getInvoice();

        PurchaseOrder purchaseOrder =
                invoice.getPurchaseOrder();

        VendorPaymentViewResponse response =
                new VendorPaymentViewResponse();

        // =========================
        // Payment Details
        // =========================
        response.setId(payment.getId());

        response.setPaymentNumber(
                payment.getPaymentNumber());

        response.setPaymentDate(
                payment.getPaymentDate());

        response.setPaymentMethod(
                payment.getPaymentMethod());

        response.setReferenceNumber(
                payment.getReferenceNumber());

        response.setAmount(
                payment.getAmount());

        response.setStatus(
                payment.getStatus());

        response.setRemarks(
                payment.getRemarks());

        // =========================
        // Invoice Details
        // =========================
        response.setInvoiceNumber(
                invoice.getInvoiceNumber());

        response.setInvoiceDate(
                invoice.getInvoiceDate());

        response.setDueDate(
                invoice.getDueDate());

        // =========================
        // Purchase Order Details
        // =========================
        response.setPoNumber(
                purchaseOrder.getPoNumber());

        // =========================
        // Vendor Details
        // =========================
        response.setVendorName(
                purchaseOrder.getVendor().getVendorName());

        // =========================
        // Employee Details
        // =========================
        if (purchaseOrder.getEmployee() != null) {

            response.setEmployeeName(
                    purchaseOrder.getEmployee().getFirstName()
                            + " "
                            + purchaseOrder.getEmployee().getLastName());

            response.setEmployeeCode(
                    purchaseOrder.getEmployee().getEmployeeCode());
        }

        // =========================
        // Address Details
        // =========================
        response.setBillingAddress(
                purchaseOrder.getBillingAddress());

        response.setDeliveryAddress(
                purchaseOrder.getDeliveryAddress());

        return response;
    }

    public ResponseEntity<Resource> downloadReceipt(Long paymentId) throws java.io.FileNotFoundException {

        Payment payment =
                paymentRepository
                        .findById(paymentId)
                        .orElseThrow(() ->
                                new RuntimeException("Payment Not Found"));

        // Enforce backend vendor ownership authorization
        Long vendorId = payment.getVendor() != null ? payment.getVendor().getId() : null;
        securityService.validateVendorAccess(vendorId);

        Invoice invoice = payment.getInvoice();
        if (invoice == null) {
            throw new RuntimeException("Invoice not found for this payment.");
        }

        String filePath = invoice.getInvoiceFileUrl();

        if (filePath == null || filePath.isBlank()) {
            throw new java.io.FileNotFoundException("Receipt File Not Found for payment id: " + paymentId);
        }

        Resource resource = fileStorageService.loadAsResource(filePath);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + resource.getFilename())
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }


}
