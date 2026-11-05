package vendor_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vendor_management.dto.VendorPaymentResponse;
import vendor_management.dto.VendorPaymentViewResponse;
import vendor_management.service.VendorPaymentService;

import java.util.List;

@RestController
@RequestMapping("/vendor/payments")
public class VendorPaymentController {

    @Autowired
    private VendorPaymentService service;

    // ===========================
    // My Payment History List
    // ===========================
    @GetMapping
    public ResponseEntity<List<VendorPaymentResponse>> getMyPayments(
            @RequestParam("vendorId") Long vendorId) {

        return ResponseEntity.ok(
                service.getMyPayments(vendorId));
    }

    // ===========================
    // View Payment Details
    // ===========================
    @GetMapping("/view/{paymentId}")
    public VendorPaymentViewResponse viewPayment(
            @PathVariable("paymentId") Long paymentId) {

        return service.viewPayment(paymentId);
    }

    // ===========================
    // Download Payment Receipt PDF
    // ===========================
    @GetMapping("/download/{paymentId}")
    public ResponseEntity<Resource> downloadReceipt(
            @PathVariable("paymentId") Long paymentId) throws Exception {

        return service.downloadReceipt(paymentId);
    }

}
