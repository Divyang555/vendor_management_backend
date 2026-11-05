package vendor_management.dto;

public class DeliveryPerformanceSummaryDTO {

    private Long totalDeliveries;
    private Long deliveredDeliveries;
    private Long pendingDeliveries;
    private Long onTimeDeliveries;
    private Long delayedDeliveries;
    private Double onTimePercentage;

    public DeliveryPerformanceSummaryDTO() {
    }

    public DeliveryPerformanceSummaryDTO(Long totalDeliveries, Long deliveredDeliveries, Long pendingDeliveries, Long onTimeDeliveries, Long delayedDeliveries, Double onTimePercentage) {
        this.totalDeliveries = totalDeliveries;
        this.deliveredDeliveries = deliveredDeliveries;
        this.pendingDeliveries = pendingDeliveries;
        this.onTimeDeliveries = onTimeDeliveries;
        this.delayedDeliveries = delayedDeliveries;
        this.onTimePercentage = onTimePercentage;
    }

    public Long getTotalDeliveries() {
        return totalDeliveries;
    }

    public void setTotalDeliveries(Long totalDeliveries) {
        this.totalDeliveries = totalDeliveries;
    }

    public Long getDeliveredDeliveries() {
        return deliveredDeliveries;
    }

    public void setDeliveredDeliveries(Long deliveredDeliveries) {
        this.deliveredDeliveries = deliveredDeliveries;
    }

    public Long getPendingDeliveries() {
        return pendingDeliveries;
    }

    public void setPendingDeliveries(Long pendingDeliveries) {
        this.pendingDeliveries = pendingDeliveries;
    }

    public Long getOnTimeDeliveries() {
        return onTimeDeliveries;
    }

    public void setOnTimeDeliveries(Long onTimeDeliveries) {
        this.onTimeDeliveries = onTimeDeliveries;
    }

    public Long getDelayedDeliveries() {
        return delayedDeliveries;
    }

    public void setDelayedDeliveries(Long delayedDeliveries) {
        this.delayedDeliveries = delayedDeliveries;
    }

    public Double getOnTimePercentage() {
        return onTimePercentage;
    }

    public void setOnTimePercentage(Double onTimePercentage) {
        this.onTimePercentage = onTimePercentage;
    }
}
