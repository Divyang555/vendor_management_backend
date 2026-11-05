package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vendor_management.dto.*;
import vendor_management.entity.*;
import vendor_management.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class VendorPerformanceService {

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public List<VendorPerformanceResponseDTO> getAllVendorPerformance() {
        List<Vendor> activeVendors = vendorRepository.findByActiveTrue();
        List<VendorPerformanceResponseDTO> performanceList = new ArrayList<>();

        for (Vendor vendor : activeVendors) {
            VendorPerformanceResponseDTO dto = calculateVendorPerformance(vendor);
            performanceList.add(dto);
        }

        return performanceList;
    }

    public VendorPerformanceDetailDTO getVendorPerformanceById(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found with ID: " + vendorId));

        if (vendor.getActive() != null && !vendor.getActive()) {
            throw new RuntimeException("Vendor not found with ID: " + vendorId);
        }

        VendorPerformanceResponseDTO metrics = calculateVendorPerformance(vendor);

        VendorPerformanceDetailDTO detailDTO = new VendorPerformanceDetailDTO();

        detailDTO.setVendorId(vendor.getId());
        detailDTO.setVendorCode(vendor.getVendorCode());
        detailDTO.setVendorName(vendor.getVendorName());
        detailDTO.setCompanyName(vendor.getCompany_name());
        detailDTO.setEmail(vendor.getEmail());
        detailDTO.setMobile(vendor.getMobile());
        detailDTO.setGstNumber(vendor.getGstNumber());
        detailDTO.setAddress(vendor.getAddress());
        detailDTO.setCreatedDate(vendor.getCreatedDate());
        detailDTO.setActive(vendor.getActive());

        detailDTO.setTotalOrders(metrics.getTotalOrders());
        detailDTO.setCompletedDeliveries(metrics.getCompletedDeliveries());
        detailDTO.setOnTimeDeliveries(metrics.getOnTimeDeliveries());

        long delayedDeliveries = metrics.getCompletedDeliveries() - metrics.getOnTimeDeliveries();
        detailDTO.setDelayedDeliveries(Math.max(0, delayedDeliveries));

        detailDTO.setOnTimeDeliveryRate(metrics.getOnTimeDeliveryRate());
        detailDTO.setOrderFulfillmentRate(metrics.getOrderFulfillmentRate());

        List<Invoice> vendorInvoices = invoiceRepository.findByVendorId(vendor.getId());
        long totalInvoices = 0;
        long approvedInvoices = 0;
        long rejectedInvoices = 0;

        for (Invoice inv : vendorInvoices) {
            if (inv.getActive() != null && !inv.getActive()) {
                continue;
            }
            totalInvoices++;
            String status = inv.getStatus() != null ? inv.getStatus().toUpperCase() : "";
            if ("APPROVED".equalsIgnoreCase(status) || "PAID".equalsIgnoreCase(status)) {
                approvedInvoices++;
            } else if ("REJECTED".equalsIgnoreCase(status)) {
                rejectedInvoices++;
            }
        }

        detailDTO.setTotalInvoices(totalInvoices);
        detailDTO.setApprovedInvoices(approvedInvoices);
        detailDTO.setRejectedInvoices(rejectedInvoices);
        detailDTO.setInvoiceApprovalRate(metrics.getInvoiceApprovalRate());

        detailDTO.setTotalSpend(metrics.getTotalSpend());
        detailDTO.setOverallScore(metrics.getOverallScore());
        detailDTO.setRatingGrade(metrics.getRatingGrade());

        // Map recent orders
        List<PurchaseOrder> poList = purchaseOrderRepository.findByVendorId(vendor.getId());
        List<RecentPurchaseOrderDTO> recentOrders = new ArrayList<>();
        int count = 0;
        for (int i = poList.size() - 1; i >= 0 && count < 5; i--) {
            PurchaseOrder po = poList.get(i);
            if (po.getActive() != null && !po.getActive()) {
                continue;
            }
            RecentPurchaseOrderDTO poDto = new RecentPurchaseOrderDTO();
            poDto.setPoNumber(po.getPoNumber());
            poDto.setVendorName(vendor.getVendorName());
            poDto.setAmount(po.getGrandTotal() != null ? po.getGrandTotal() : 0.0);
            poDto.setStatus(po.getStatus());
            recentOrders.add(poDto);
            count++;
        }
        detailDTO.setRecentOrders(recentOrders);

        // Map recent payments
        List<Payment> paymentList = paymentRepository.findByVendorId(vendor.getId());
        List<PaymentResponse> recentPayments = new ArrayList<>();
        count = 0;
        for (int i = paymentList.size() - 1; i >= 0 && count < 5; i--) {
            Payment payment = paymentList.get(i);
            if (payment.getActive() != null && !payment.getActive()) {
                continue;
            }
            PaymentResponse pResp = new PaymentResponse();
            pResp.setId(payment.getId());
            pResp.setPaymentNumber(payment.getPaymentNumber());
            pResp.setInvoiceNumber(payment.getInvoice() != null ? payment.getInvoice().getInvoiceNumber() : "");
            pResp.setVendorName(vendor.getVendorName());
            pResp.setAmount(payment.getAmount());
            pResp.setPaymentDate(payment.getPaymentDate());
            pResp.setPaymentMethod(payment.getPaymentMethod());
            pResp.setReferenceNumber(payment.getReferenceNumber());
            pResp.setRemarks(payment.getRemarks());
            pResp.setStatus(payment.getStatus());
            pResp.setActive(payment.getActive());
            recentPayments.add(pResp);
            count++;
        }
        detailDTO.setRecentPayments(recentPayments);

        return detailDTO;
    }

    private VendorPerformanceResponseDTO calculateVendorPerformance(Vendor vendor) {
        VendorPerformanceResponseDTO dto = new VendorPerformanceResponseDTO();
        dto.setVendorId(vendor.getId());
        dto.setVendorCode(vendor.getVendorCode());
        dto.setVendorName(vendor.getVendorName());
        dto.setCompanyName(vendor.getCompany_name());

        List<PurchaseOrder> vendorOrders = purchaseOrderRepository.findByVendorId(vendor.getId());
        long totalOrders = 0;
        for (PurchaseOrder po : vendorOrders) {
            if (po.getActive() == null || po.getActive()) {
                totalOrders++;
            }
        }
        dto.setTotalOrders(totalOrders);

        List<Delivery> vendorDeliveries = deliveryRepository.findAllByVendorId(vendor.getId());
        long completedDeliveries = 0;
        long onTimeDeliveries = 0;

        java.util.Set<Long> completedPoIds = new java.util.HashSet<>();

        for (Delivery d : vendorDeliveries) {
            if (d.getActive() != null && !d.getActive()) {
                continue;
            }
            if ("DELIVERED".equalsIgnoreCase(d.getStatus())) {
                completedDeliveries++;

                if (d.getPurchaseOrder() != null && d.getPurchaseOrder().getId() != null) {
                    completedPoIds.add(d.getPurchaseOrder().getId());
                }

                LocalDate actualDate = d.getDeliveryDate() != null ? d.getDeliveryDate() :
                        (d.getLastUpdatedDate() != null ? d.getLastUpdatedDate() : d.getDispatchDate());

                if (actualDate != null && d.getExpectedDate() != null) {
                    if (!actualDate.isAfter(d.getExpectedDate())) {
                        onTimeDeliveries++;
                    }
                }
            }
        }

        dto.setCompletedDeliveries(completedDeliveries);
        dto.setOnTimeDeliveries(onTimeDeliveries);

        List<Payment> vendorPayments = paymentRepository.findByVendorId(vendor.getId());
        double totalSpend = 0.0;
        for (Payment payment : vendorPayments) {
            if (payment.getActive() != null && !payment.getActive()) {
                continue;
            }
            if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                if (payment.getAmount() != null) {
                    totalSpend += payment.getAmount();
                }
            }
        }
        dto.setTotalSpend(roundTwoDecimals(totalSpend));

        double onTimeDeliveryRate = completedDeliveries == 0 ? 0.0 :
                roundTwoDecimals(((double) onTimeDeliveries / completedDeliveries) * 100.0);
        dto.setOnTimeDeliveryRate(onTimeDeliveryRate);

        long fulfilledOrdersCount = completedPoIds.size();
        double orderFulfillmentRate = totalOrders == 0 ? 0.0 :
                roundTwoDecimals(((double) fulfilledOrdersCount / totalOrders) * 100.0);
        dto.setOrderFulfillmentRate(orderFulfillmentRate);

        List<Invoice> vendorInvoices = invoiceRepository.findByVendorId(vendor.getId());
        long totalInvoices = 0;
        long approvedOrPaidInvoices = 0;

        for (Invoice inv : vendorInvoices) {
            if (inv.getActive() != null && !inv.getActive()) {
                continue;
            }
            totalInvoices++;
            String status = inv.getStatus() != null ? inv.getStatus().toUpperCase() : "";
            if ("APPROVED".equalsIgnoreCase(status) || "PAID".equalsIgnoreCase(status)) {
                approvedOrPaidInvoices++;
            }
        }

        double invoiceApprovalRate = totalInvoices == 0 ? 0.0 :
                roundTwoDecimals(((double) approvedOrPaidInvoices / totalInvoices) * 100.0);
        dto.setInvoiceApprovalRate(invoiceApprovalRate);

        double overallScore = roundTwoDecimals(
                (0.50 * onTimeDeliveryRate) +
                (0.30 * orderFulfillmentRate) +
                (0.20 * invoiceApprovalRate)
        );
        dto.setOverallScore(overallScore);

        String ratingGrade;
        if (overallScore >= 90.0) {
            ratingGrade = "EXCELLENT";
        } else if (overallScore >= 75.0) {
            ratingGrade = "GOOD";
        } else if (overallScore >= 60.0) {
            ratingGrade = "AVERAGE";
        } else {
            ratingGrade = "POOR";
        }
        dto.setRatingGrade(ratingGrade);

        return dto;
    }

    private double roundTwoDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
