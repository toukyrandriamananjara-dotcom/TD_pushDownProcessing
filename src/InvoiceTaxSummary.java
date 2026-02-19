import java.math.BigDecimal;

public class InvoiceTaxSummary {
    private Integer id;
    private String customerName;
    private InvoiceStatus status;
    private BigDecimal totalHt;
    private BigDecimal totalTva;
    private BigDecimal totalTtc;

    public InvoiceTaxSummary() {}

    public InvoiceTaxSummary(Integer id, String customerName, InvoiceStatus status,
                             BigDecimal totalHt, BigDecimal totalTva, BigDecimal totalTtc) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.totalHt = totalHt;
        this.totalTva = totalTva;
        this.totalTtc = totalTtc;
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getCustomerName() {
        return customerName;
    }
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    public InvoiceStatus getStatus() {
        return status;
    }
    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }
    public BigDecimal getTotalHt() {
        return totalHt;
    }
    public void setTotalHt(BigDecimal totalHt) {
        this.totalHt = totalHt;
    }
    public BigDecimal getTotalTva() {
        return totalTva;
    }
    public void setTotalTva(BigDecimal totalTva) {
        this.totalTva = totalTva;
    }
    public BigDecimal getTotalTtc() {
        return totalTtc;
    }
    public void setTotalTtc(BigDecimal totalTtc) {
        this.totalTtc = totalTtc;
    }

    @Override
    public String toString() {
        return id + " | HT " + String.format("%.2f", totalHt) +
                " | TVA " + String.format("%.2f", totalTva) +
                " | TTC " + String.format("%.2f", totalTtc);
    }
}