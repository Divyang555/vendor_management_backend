package vendor_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vendor_management.dto.VendorShipmentResponse;
import vendor_management.dto.VendorShipmentViewResponse;
import vendor_management.service.VendorShipmentService;

import java.util.List;

@RestController
@RequestMapping("/vendor/shipments")
public class VendorShipmentController {

    @Autowired
    private VendorShipmentService service;

    // ==========================================
    // Vendor Shipment History List
    // ==========================================
    @GetMapping
    public ResponseEntity<List<VendorShipmentResponse>> getMyShipments(
            @RequestParam("vendorId") Long vendorId) {

        return ResponseEntity.ok(
                service.getMyShipments(vendorId));
    }

    @GetMapping("/test")
    public String test() {
        return "Shipment Working";
    }
    // ==========================================
    // View Shipment Details
    // ==========================================
    @GetMapping("/view/{shipmentId}")
    public VendorShipmentViewResponse viewShipment(
            @PathVariable("shipmentId") Long shipmentId) {

        return service.viewShipment(shipmentId);
    }

    // ==========================================
    // Download Delivery Proof
    // ==========================================
    @GetMapping("/download/{shipmentId}")
    public ResponseEntity<byte[]> downloadProof(
            @PathVariable Long shipmentId) throws Exception {

        return service.downloadProof(shipmentId);
    }

}
