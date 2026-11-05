package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import vendor_management.dto.VendorShipmentResponse;
import vendor_management.dto.VendorShipmentViewResponse;
import vendor_management.entity.Delivery;
import vendor_management.entity.Invoice;
import vendor_management.entity.PurchaseOrder;
import vendor_management.repository.DeliveryRepository;
import vendor_management.repository.InvoiceRepository;
import vendor_management.security.SecurityService;

import java.util.List;

@Service
public class VendorShipmentService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private FileStorageService fileStorageService;

    // 1. Get vendor shipments list
    public List<VendorShipmentResponse> getMyShipments(Long vendorId) {
        // Enforce backend vendor ownership authorization
        securityService.validateVendorAccess(vendorId);

        List<Delivery> deliveries =
                deliveryRepository.findByPurchaseOrderVendorId(vendorId);

        return deliveries.stream().map(delivery -> {

            PurchaseOrder purchaseOrder =
                    delivery.getPurchaseOrder();

            VendorShipmentResponse response =
                    new VendorShipmentResponse();

            response.setId(
                    delivery.getId());

            response.setDeliveryCode(
                    delivery.getDeliveryCode());

            response.setPoNumber(
                    purchaseOrder.getPoNumber());

            Invoice invoice =
                    invoiceRepository
                            .findByPurchaseOrderId(
                                    purchaseOrder.getId())
                            .orElse(null);

            if (invoice != null) {

                response.setInvoiceNumber(
                        invoice.getInvoiceNumber());
            }

            response.setVendorName(
                    purchaseOrder.getVendor()
                            .getVendorName());

            if (purchaseOrder.getEmployee() != null) {

                response.setEmployeeName(
                        purchaseOrder.getEmployee()
                                .getFirstName()
                                + " "
                                + purchaseOrder.getEmployee()
                                .getLastName());
            }

            response.setDispatchDate(
                    delivery.getDispatchDate());

            response.setExpectedDate(
                    delivery.getExpectedDate());

            response.setDeliveryDate(
                    delivery.getDeliveryDate());

            response.setCurrentLocation(
                    delivery.getCurrentLocation());

            response.setStatus(
                    delivery.getStatus());

            return response;

        }).toList();
    }

    // 2. View single shipment details
    public VendorShipmentViewResponse viewShipment(Long shipmentId) {

        Delivery delivery =
                deliveryRepository
                        .findById(shipmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Shipment Not Found"));

        // Enforce backend vendor ownership authorization
        Long vendorId = (delivery.getPurchaseOrder() != null && delivery.getPurchaseOrder().getVendor() != null)
                ? delivery.getPurchaseOrder().getVendor().getId() : null;
        securityService.validateVendorAccess(vendorId);

        PurchaseOrder purchaseOrder =
                delivery.getPurchaseOrder();

        Invoice invoice =
                invoiceRepository
                        .findByPurchaseOrderId(
                                purchaseOrder.getId())
                        .orElse(null);

        VendorShipmentViewResponse response =
                new VendorShipmentViewResponse();

        response.setId(
                delivery.getId());

        response.setDeliveryCode(
                delivery.getDeliveryCode());

        response.setDispatchDate(
                delivery.getDispatchDate());

        response.setExpectedDate(
                delivery.getExpectedDate());

        response.setDeliveryDate(
                delivery.getDeliveryDate());

        response.setCurrentLocation(
                delivery.getCurrentLocation());

        response.setStatus(
                delivery.getStatus());

        response.setRemarks(
                delivery.getRemarks());

        response.setProofImageUrl(
                delivery.getProofImageUrl());

        response.setPoNumber(
                purchaseOrder.getPoNumber());

        if (invoice != null) {

            response.setInvoiceNumber(
                    invoice.getInvoiceNumber());
        }

        response.setVendorName(
                purchaseOrder.getVendor()
                        .getVendorName());

        if (purchaseOrder.getEmployee() != null) {

            response.setEmployeeName(
                    purchaseOrder.getEmployee()
                            .getFirstName()
                            + " "
                            + purchaseOrder.getEmployee()
                            .getLastName());

            response.setEmployeeCode(
                    purchaseOrder.getEmployee()
                            .getEmployeeCode());
        }

        response.setBillingAddress(
                purchaseOrder.getBillingAddress());

        response.setDeliveryAddress(
                purchaseOrder.getDeliveryAddress());

        return response;
    }

    // 3. Download delivery proof
    public ResponseEntity<byte[]> downloadProof(Long shipmentId) throws java.io.FileNotFoundException, java.io.IOException {

        Delivery delivery = deliveryRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment Not Found"));

        // Enforce backend vendor ownership authorization
        Long vendorId = (delivery.getPurchaseOrder() != null && delivery.getPurchaseOrder().getVendor() != null)
                ? delivery.getPurchaseOrder().getVendor().getId() : null;
        securityService.validateVendorAccess(vendorId);

        String proof = delivery.getProofImageUrl();

        if (proof == null || proof.isBlank()) {
            throw new java.io.FileNotFoundException("Proof Image Not Found for shipment id: " + shipmentId);
        }

        // Case 1: Base64 encoded image data URL
        if (proof.startsWith("data:") || proof.contains("base64,")) {
            String[] parts = proof.split(",");
            String imageData = parts.length > 1 ? parts[1] : parts[0];
            byte[] imageBytes = java.util.Base64.getDecoder().decode(imageData);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"proof.png\"")
                    .contentType(MediaType.IMAGE_PNG)
                    .body(imageBytes);
        }

        // Case 2: File stored on persistent storage
        java.nio.file.Path filePath = fileStorageService.resolveFile(proof);
        if (!java.nio.file.Files.exists(filePath)) {
            throw new java.io.FileNotFoundException("Proof Image Not Found on storage: " + proof);
        }
        byte[] imageBytes = java.nio.file.Files.readAllBytes(filePath);

            String filename = filePath.getFileName().toString();
            MediaType mediaType = filename.toLowerCase().endsWith(".jpg") || filename.toLowerCase().endsWith(".jpeg")
                    ? MediaType.IMAGE_JPEG : MediaType.IMAGE_PNG;

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .contentType(mediaType)
                    .body(imageBytes);
    }

}
