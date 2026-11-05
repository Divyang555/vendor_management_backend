package vendor_management.dto;

public class SpendingTrendResponseDTO {

    private String month;
    private Double poAmount;
    private Double paidAmount;

    public SpendingTrendResponseDTO() {
    }

    public SpendingTrendResponseDTO(String month, Double poAmount, Double paidAmount) {
        this.month = month;
        this.poAmount = poAmount;
        this.paidAmount = paidAmount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Double getPoAmount() {
        return poAmount;
    }

    public void setPoAmount(Double poAmount) {
        this.poAmount = poAmount;
    }

    public Double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(Double paidAmount) {
        this.paidAmount = paidAmount;
    }
}
