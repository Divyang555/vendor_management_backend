package vendor_management.dto;

import java.time.LocalDate;

public class ReportsSummaryResponseDTO {

    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalPurchaseOrderValue;
    private Double totalAmountPaid;
    private Double totalPendingPayments;
    private Long totalOrdersPlaced;
    private Long totalDeliveriesCompleted;
    private Double onTimeDeliveryPercentage;

    public ReportsSummaryResponseDTO() {
    }

    public ReportsSummaryResponseDTO(LocalDate startDate, LocalDate endDate, Double totalPurchaseOrderValue, Double totalAmountPaid, Double totalPendingPayments, Long totalOrdersPlaced, Long totalDeliveriesCompleted, Double onTimeDeliveryPercentage) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPurchaseOrderValue = totalPurchaseOrderValue;
        this.totalAmountPaid = totalAmountPaid;
        this.totalPendingPayments = totalPendingPayments;
        this.totalOrdersPlaced = totalOrdersPlaced;
        this.totalDeliveriesCompleted = totalDeliveriesCompleted;
        this.onTimeDeliveryPercentage = onTimeDeliveryPercentage;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Double getTotalPurchaseOrderValue() {
        return totalPurchaseOrderValue;
    }

    public void setTotalPurchaseOrderValue(Double totalPurchaseOrderValue) {
        this.totalPurchaseOrderValue = totalPurchaseOrderValue;
    }

    public Double getTotalAmountPaid() {
        return totalAmountPaid;
    }

    public void setTotalAmountPaid(Double totalAmountPaid) {
        this.totalAmountPaid = totalAmountPaid;
    }

    public Double getTotalPendingPayments() {
        return totalPendingPayments;
    }

    public void setTotalPendingPayments(Double totalPendingPayments) {
        this.totalPendingPayments = totalPendingPayments;
    }

    public Long getTotalOrdersPlaced() {
        return totalOrdersPlaced;
    }

    public void setTotalOrdersPlaced(Long totalOrdersPlaced) {
        this.totalOrdersPlaced = totalOrdersPlaced;
    }

    public Long getTotalDeliveriesCompleted() {
        return totalDeliveriesCompleted;
    }

    public void setTotalDeliveriesCompleted(Long totalDeliveriesCompleted) {
        this.totalDeliveriesCompleted = totalDeliveriesCompleted;
    }

    public Double getOnTimeDeliveryPercentage() {
        return onTimeDeliveryPercentage;
    }

    public void setOnTimeDeliveryPercentage(Double onTimeDeliveryPercentage) {
        this.onTimeDeliveryPercentage = onTimeDeliveryPercentage;
    }
}
