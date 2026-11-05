package vendor_management.dto;

public class VendorPerformanceResponseDTO {

    private Long vendorId;
    private String vendorCode;
    private String vendorName;
    private String companyName;
    private Long totalOrders;
    private Long completedDeliveries;
    private Long onTimeDeliveries;
    private Double totalSpend;
    private Double onTimeDeliveryRate;
    private Double orderFulfillmentRate;
    private Double invoiceApprovalRate;
    private Double overallScore;
    private String ratingGrade;

    public VendorPerformanceResponseDTO() {
    }

    public Long getVendorId() {
        return vendorId;
    }

    public void setVendorId(Long vendorId) {
        this.vendorId = vendorId;
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public Long getCompletedDeliveries() {
        return completedDeliveries;
    }

    public void setCompletedDeliveries(Long completedDeliveries) {
        this.completedDeliveries = completedDeliveries;
    }

    public Long getOnTimeDeliveries() {
        return onTimeDeliveries;
    }

    public void setOnTimeDeliveries(Long onTimeDeliveries) {
        this.onTimeDeliveries = onTimeDeliveries;
    }

    public Double getTotalSpend() {
        return totalSpend;
    }

    public void setTotalSpend(Double totalSpend) {
        this.totalSpend = totalSpend;
    }

    public Double getOnTimeDeliveryRate() {
        return onTimeDeliveryRate;
    }

    public void setOnTimeDeliveryRate(Double onTimeDeliveryRate) {
        this.onTimeDeliveryRate = onTimeDeliveryRate;
    }

    public Double getOrderFulfillmentRate() {
        return orderFulfillmentRate;
    }

    public void setOrderFulfillmentRate(Double orderFulfillmentRate) {
        this.orderFulfillmentRate = orderFulfillmentRate;
    }

    public Double getInvoiceApprovalRate() {
        return invoiceApprovalRate;
    }

    public void setInvoiceApprovalRate(Double invoiceApprovalRate) {
        this.invoiceApprovalRate = invoiceApprovalRate;
    }

    public Double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Double overallScore) {
        this.overallScore = overallScore;
    }

    public String getRatingGrade() {
        return ratingGrade;
    }

    public void setRatingGrade(String ratingGrade) {
        this.ratingGrade = ratingGrade;
    }
}
