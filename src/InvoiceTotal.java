import java.math.BigDecimal;

public class InvoiceTotal {
    private Integer id;
    private String customerName;
    private InvoiceStatus status;
    private BigDecimal total;

    public InvoiceTotal() {}

    public InvoiceTotal(Integer id, String customerName, InvoiceStatus status, BigDecimal total) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.total = total;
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
    public BigDecimal getTotal() {
        return total;
    }
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return id + " | " + customerName + " | " + total;
    }
}