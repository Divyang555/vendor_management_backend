package vendor_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vendor_management.dto.VendorInvoiceRequest;
import vendor_management.dto.VendorInvoiceResponse;
import vendor_management.dto.VendorInvoiceViewResponse;
import vendor_management.service.VendorInvoiceService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/vendor/invoices")
public class VendorInvoiceController {

    @Autowired
    private VendorInvoiceService service;

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VendorInvoiceResponse createInvoice(

            @ModelAttribute VendorInvoiceRequest request,

            @RequestParam("invoiceFile") MultipartFile invoiceFile){

        return service.createInvoice(
                request,
                invoiceFile);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadInvoice(
            @PathVariable("id") Long id) throws Exception {

        return service.downloadInvoice(id);
    }

    @GetMapping("/view/{purchaseOrderId}")
    public VendorInvoiceViewResponse
    viewInvoice(

            @PathVariable("purchaseOrderId")
            Long purchaseOrderId){

        return service.viewInvoice(
                purchaseOrderId);
    }

    @PutMapping("/{invoiceId}")
    public ResponseEntity<VendorInvoiceResponse> updateInvoice(

            @PathVariable("invoiceId") Long invoiceId,

            @ModelAttribute VendorInvoiceRequest request,

            @RequestParam(value = "invoiceFile",
                    required = false)
            MultipartFile invoiceFile) {

        return ResponseEntity.ok(
                service.updateInvoice(
                        invoiceId,
                        request,
                        invoiceFile));
    }

    @GetMapping("/edit/{purchaseOrderId}")
    public ResponseEntity<VendorInvoiceViewResponse> getInvoiceForEdit(
            @PathVariable("purchaseOrderId") Long purchaseOrderId) {

        return ResponseEntity.ok(
                service.viewInvoice(purchaseOrderId));
    }

    @GetMapping
    public ResponseEntity<List<VendorInvoiceResponse>> getMyInvoices(
            @RequestParam("vendorId") Long vendorId) {

        return ResponseEntity.ok(
                service.getMyInvoices(vendorId));
    }

    @GetMapping("/view-by-id/{invoiceId}")
    public VendorInvoiceViewResponse viewInvoiceByInvoiceId(
            @PathVariable("invoiceId") Long invoiceId) {

        return service.viewInvoiceByInvoiceId(invoiceId);
    }

}
