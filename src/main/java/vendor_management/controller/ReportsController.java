package vendor_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vendor_management.dto.*;
import vendor_management.service.ReportsService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/admin/reports")
public class ReportsController {

    @Autowired
    private ReportsService reportsService;

    @GetMapping("/summary")
    public ResponseEntity<ReportsSummaryResponseDTO> getSummary(
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        ReportsSummaryResponseDTO summary = reportsService.getSummary(startDate, endDate);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/spending-trends")
    public ResponseEntity<List<SpendingTrendResponseDTO>> getSpendingTrends(
            @RequestParam(value = "period", defaultValue = "monthly") String period,
            @RequestParam(value = "year", defaultValue = "2026") int year) {

        List<SpendingTrendResponseDTO> trends = reportsService.getSpendingTrends(period, year);
        return ResponseEntity.ok(trends);
    }

    @GetMapping("/purchase-order-status-breakdown")
    public ResponseEntity<List<PurchaseOrderStatusReportDTO>> getPurchaseOrderStatusBreakdown() {

        List<PurchaseOrderStatusReportDTO> breakdown = reportsService.getPurchaseOrderStatusBreakdown();
        return ResponseEntity.ok(breakdown);
    }

    @GetMapping("/delivery-performance-summary")
    public ResponseEntity<DeliveryPerformanceSummaryDTO> getDeliveryPerformanceSummary() {

        DeliveryPerformanceSummaryDTO summary = reportsService.getDeliveryPerformanceSummary();
        return ResponseEntity.ok(summary);
    }
}
