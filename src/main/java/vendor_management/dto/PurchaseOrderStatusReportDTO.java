package vendor_management.dto;

public class PurchaseOrderStatusReportDTO {

    private String status;
    private Long count;
    private Double amount;

    public PurchaseOrderStatusReportDTO() {
    }

    public PurchaseOrderStatusReportDTO(String status, Long count, Double amount) {
        this.status = status;
        this.count = count;
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}
