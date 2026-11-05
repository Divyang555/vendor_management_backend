package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vendor_management.dto.*;
import vendor_management.entity.Delivery;
import vendor_management.entity.Payment;
import vendor_management.entity.PurchaseOrder;
import vendor_management.repository.DeliveryRepository;
import vendor_management.repository.InvoiceRepository;
import vendor_management.repository.PaymentRepository;
import vendor_management.repository.PurchaseOrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportsService {

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    public ReportsSummaryResponseDTO getSummary(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.of(LocalDate.now().getYear(), 1, 1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }

        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAll();
        double totalPoValue = 0.0;
        long totalOrdersPlaced = 0;

        for (PurchaseOrder po : allOrders) {
            if (po.getActive() != null && !po.getActive()) {
                continue;
            }
            LocalDate poDate = po.getOrderDate() != null ? po.getOrderDate() : po.getCreatedDate();
            if (poDate != null && !poDate.isBefore(startDate) && !poDate.isAfter(endDate)) {
                totalOrdersPlaced++;
                if (po.getGrandTotal() != null) {
                    totalPoValue += po.getGrandTotal();
                }
            }
        }

        List<Payment> allPayments = paymentRepository.findAll();
        double totalAmountPaid = 0.0;
        double totalPendingPayments = 0.0;

        for (Payment payment : allPayments) {
            if (payment.getActive() != null && !payment.getActive()) {
                continue;
            }
            LocalDate pDate = payment.getPaymentDate() != null ? payment.getPaymentDate() : payment.getCreatedDate();
            if (pDate != null && !pDate.isBefore(startDate) && !pDate.isAfter(endDate)) {
                if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                    if (payment.getAmount() != null) {
                        totalAmountPaid += payment.getAmount();
                    }
                } else if ("PENDING".equalsIgnoreCase(payment.getStatus())) {
                    if (payment.getAmount() != null) {
                        totalPendingPayments += payment.getAmount();
                    }
                }
            }
        }

        List<Delivery> allDeliveries = deliveryRepository.findAll();
        long totalDeliveriesCompleted = 0;
        long onTimeCount = 0;

        for (Delivery delivery : allDeliveries) {
            if (delivery.getActive() != null && !delivery.getActive()) {
                continue;
            }
            if ("DELIVERED".equalsIgnoreCase(delivery.getStatus())) {
                LocalDate dDate = delivery.getDeliveryDate() != null ? delivery.getDeliveryDate() :
                        (delivery.getLastUpdatedDate() != null ? delivery.getLastUpdatedDate() :
                        (delivery.getDispatchDate() != null ? delivery.getDispatchDate() : delivery.getCreatedDate()));
                if (dDate != null && !dDate.isBefore(startDate) && !dDate.isAfter(endDate)) {
                    totalDeliveriesCompleted++;
                    if (delivery.getExpectedDate() != null) {
                        if (!dDate.isAfter(delivery.getExpectedDate())) {
                            onTimeCount++;
                        }
                    }
                }
            }
        }

        double onTimePercentage = totalDeliveriesCompleted == 0 ? 0.0 :
                roundTwoDecimals(((double) onTimeCount / totalDeliveriesCompleted) * 100.0);

        return new ReportsSummaryResponseDTO(
                startDate,
                endDate,
                roundTwoDecimals(totalPoValue),
                roundTwoDecimals(totalAmountPaid),
                roundTwoDecimals(totalPendingPayments),
                totalOrdersPlaced,
                totalDeliveriesCompleted,
                onTimePercentage
        );
    }

    public List<SpendingTrendResponseDTO> getSpendingTrends(String period, int year) {
        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAll();
        List<Payment> allPayments = paymentRepository.findAll();

        Map<Integer, Double> monthlyPoMap = new LinkedHashMap<>();
        Map<Integer, Double> monthlyPaidMap = new LinkedHashMap<>();

        for (int m = 1; m <= 12; m++) {
            monthlyPoMap.put(m, 0.0);
            monthlyPaidMap.put(m, 0.0);
        }

        for (PurchaseOrder po : allOrders) {
            if (po.getActive() != null && !po.getActive()) {
                continue;
            }
            LocalDate poDate = po.getOrderDate() != null ? po.getOrderDate() : po.getCreatedDate();
            if (poDate != null && poDate.getYear() == year) {
                int monthVal = poDate.getMonthValue();
                double amount = po.getGrandTotal() != null ? po.getGrandTotal() : 0.0;
                monthlyPoMap.put(monthVal, monthlyPoMap.getOrDefault(monthVal, 0.0) + amount);
            }
        }

        for (Payment payment : allPayments) {
            if (payment.getActive() != null && !payment.getActive()) {
                continue;
            }
            if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                LocalDate pDate = payment.getPaymentDate() != null ? payment.getPaymentDate() : payment.getCreatedDate();
                if (pDate != null && pDate.getYear() == year) {
                    int monthVal = pDate.getMonthValue();
                    double amount = payment.getAmount() != null ? payment.getAmount() : 0.0;
                    monthlyPaidMap.put(monthVal, monthlyPaidMap.getOrDefault(monthVal, 0.0) + amount);
                }
            }
        }

        List<SpendingTrendResponseDTO> trendList = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            String monthName = Month.of(m).name().substring(0, 1)
                    + Month.of(m).name().substring(1, 3).toLowerCase();
            double poAmt = roundTwoDecimals(monthlyPoMap.get(m));
            double paidAmt = roundTwoDecimals(monthlyPaidMap.get(m));

            trendList.add(new SpendingTrendResponseDTO(monthName, poAmt, paidAmt));
        }

        return trendList;
    }

    public List<PurchaseOrderStatusReportDTO> getPurchaseOrderStatusBreakdown() {
        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAll();

        Map<String, Long> countMap = new LinkedHashMap<>();
        Map<String, Double> amountMap = new LinkedHashMap<>();

        countMap.put("APPROVED", 0L);
        countMap.put("PENDING", 0L);
        countMap.put("REJECTED", 0L);

        amountMap.put("APPROVED", 0.0);
        amountMap.put("PENDING", 0.0);
        amountMap.put("REJECTED", 0.0);

        for (PurchaseOrder po : allOrders) {
            if (po.getActive() != null && !po.getActive()) {
                continue;
            }
            String status = po.getStatus() != null ? po.getStatus().toUpperCase() : "PENDING";
            double amount = po.getGrandTotal() != null ? po.getGrandTotal() : 0.0;

            countMap.put(status, countMap.getOrDefault(status, 0L) + 1);
            amountMap.put(status, amountMap.getOrDefault(status, 0.0) + amount);
        }

        List<PurchaseOrderStatusReportDTO> result = new ArrayList<>();
        for (String status : countMap.keySet()) {
            result.add(new PurchaseOrderStatusReportDTO(
                    status,
                    countMap.get(status),
                    roundTwoDecimals(amountMap.get(status))
            ));
        }

        return result;
    }

    public DeliveryPerformanceSummaryDTO getDeliveryPerformanceSummary() {
        List<Delivery> allDeliveries = deliveryRepository.findAll();

        long totalDeliveries = 0;
        long deliveredDeliveries = 0;
        long pendingDeliveries = 0;
        long onTimeDeliveries = 0;
        long delayedDeliveries = 0;

        for (Delivery delivery : allDeliveries) {
            if (delivery.getActive() != null && !delivery.getActive()) {
                continue;
            }
            totalDeliveries++;

            if ("DELIVERED".equalsIgnoreCase(delivery.getStatus())) {
                deliveredDeliveries++;

                LocalDate actualDate = delivery.getDeliveryDate() != null ? delivery.getDeliveryDate() :
                        (delivery.getLastUpdatedDate() != null ? delivery.getLastUpdatedDate() : delivery.getDispatchDate());

                if (actualDate != null && delivery.getExpectedDate() != null) {
                    if (!actualDate.isAfter(delivery.getExpectedDate())) {
                        onTimeDeliveries++;
                    } else {
                        delayedDeliveries++;
                    }
                }
            } else {
                pendingDeliveries++;
            }
        }

        double onTimePercentage = deliveredDeliveries == 0 ? 0.0 :
                roundTwoDecimals(((double) onTimeDeliveries / deliveredDeliveries) * 100.0);

        return new DeliveryPerformanceSummaryDTO(
                totalDeliveries,
                deliveredDeliveries,
                pendingDeliveries,
                onTimeDeliveries,
                delayedDeliveries,
                onTimePercentage
        );
    }

    private double roundTwoDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
