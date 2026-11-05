package vendor_management.dto;

import java.time.LocalDate;
import java.util.List;

public class VendorPerformanceDetailDTO {

    private Long vendorId;
    private String vendorCode;
    private String vendorName;
    private String companyName;
    private String email;
    private String mobile;
    private String gstNumber;
    private String address;
    private LocalDate createdDate;
    private Boolean active;

    private Long totalOrders;
    private Long completedDeliveries;
    private Long onTimeDeliveries;
    private Long delayedDeliveries;
    private Double onTimeDeliveryRate;
    private Double orderFulfillmentRate;

    private Long totalInvoices;
    private Long approvedInvoices;
    private Long rejectedInvoices;
    private Double invoiceApprovalRate;

    private Double totalSpend;
    private Double overallScore;
    private String ratingGrade;

    private List<RecentPurchaseOrderDTO> recentOrders;
    private List<PaymentResponse> recentPayments;

    public VendorPerformanceDetailDTO() {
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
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

    public Long getDelayedDeliveries() {
        return delayedDeliveries;
    }

    public void setDelayedDeliveries(Long delayedDeliveries) {
        this.delayedDeliveries = delayedDeliveries;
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

    public Long getTotalInvoices() {
        return totalInvoices;
    }

    public void setTotalInvoices(Long totalInvoices) {
        this.totalInvoices = totalInvoices;
    }

    public Long getApprovedInvoices() {
        return approvedInvoices;
    }

    public void setApprovedInvoices(Long approvedInvoices) {
        this.approvedInvoices = approvedInvoices;
    }

    public Long getRejectedInvoices() {
        return rejectedInvoices;
    }

    public void setRejectedInvoices(Long rejectedInvoices) {
        this.rejectedInvoices = rejectedInvoices;
    }

    public Double getInvoiceApprovalRate() {
        return invoiceApprovalRate;
    }

    public void setInvoiceApprovalRate(Double invoiceApprovalRate) {
        this.invoiceApprovalRate = invoiceApprovalRate;
    }

    public Double getTotalSpend() {
        return totalSpend;
    }

    public void setTotalSpend(Double totalSpend) {
        this.totalSpend = totalSpend;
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

    public List<RecentPurchaseOrderDTO> getRecentOrders() {
        return recentOrders;
    }

    public void setRecentOrders(List<RecentPurchaseOrderDTO> recentOrders) {
        this.recentOrders = recentOrders;
    }

    public List<PaymentResponse> getRecentPayments() {
        return recentPayments;
    }

    public void setRecentPayments(List<PaymentResponse> recentPayments) {
        this.recentPayments = recentPayments;
    }
}
