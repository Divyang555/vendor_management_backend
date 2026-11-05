package vendor_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vendor_management.dto.VendorPerformanceDetailDTO;
import vendor_management.dto.VendorPerformanceResponseDTO;
import vendor_management.service.VendorPerformanceService;

import java.util.List;

@RestController
@RequestMapping("/admin/vendor-performance")
public class VendorPerformanceController {

    @Autowired
    private VendorPerformanceService vendorPerformanceService;

    @GetMapping
    public ResponseEntity<List<VendorPerformanceResponseDTO>> getAllVendorPerformance() {
        List<VendorPerformanceResponseDTO> list = vendorPerformanceService.getAllVendorPerformance();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{vendorId}")
    public ResponseEntity<VendorPerformanceDetailDTO> getVendorPerformanceById(@PathVariable("vendorId") Long vendorId) {
        VendorPerformanceDetailDTO detail = vendorPerformanceService.getVendorPerformanceById(vendorId);
        return ResponseEntity.ok(detail);
    }
}
