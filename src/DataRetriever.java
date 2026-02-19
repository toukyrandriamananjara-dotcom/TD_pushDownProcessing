import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    public List<InvoiceTotal> findInvoiceTotals() {
        List<InvoiceTotal> results = new ArrayList<>();

        String sql = """
            SELECT i.id, i.customer_name, i.status,
                   COALESCE(SUM(il.quantity * il.unit_price), 0) as total
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
            """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InvoiceTotal invoiceTotal = new InvoiceTotal();
                invoiceTotal.setId(rs.getInt("id"));
                invoiceTotal.setCustomerName(rs.getString("customer_name"));
                invoiceTotal.setStatus(InvoiceStatus.valueOf(rs.getString("status")));
                invoiceTotal.setTotal(rs.getBigDecimal("total"));

                results.add(invoiceTotal);
            }
            System.out.println("Nombre de factures trouvées : " + results.size());

        } catch (SQLException e) {
            System.err.println("Erreur SQL : " + e.getMessage());
            e.printStackTrace();
        }
        return results;
    }

    public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() {
        List<InvoiceTotal> results = new ArrayList<>();

        String sql = """
            SELECT i.id, i.customer_name, i.status, 
                   COALESCE(SUM(il.quantity * il.unit_price), 0) as total
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            WHERE i.status IN ('CONFIRMED', 'PAID')
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
            """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InvoiceTotal invoiceTotal = new InvoiceTotal();
                invoiceTotal.setId(rs.getInt("id"));
                invoiceTotal.setCustomerName(rs.getString("customer_name"));
                invoiceTotal.setStatus(InvoiceStatus.valueOf(rs.getString("status")));
                invoiceTotal.setTotal(rs.getBigDecimal("total"));
                results.add(invoiceTotal);
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL Q2: " + e.getMessage());
            e.printStackTrace();
        }
        return results;
    }

    public InvoiceStatusTotals computeStatusTotals() {
        InvoiceStatusTotals totals = new InvoiceStatusTotals();

        String sql = """
        SELECT 
            COALESCE(SUM(CASE WHEN i.status = 'PAID' THEN il.quantity * il.unit_price ELSE 0 END), 0) as total_paid,
            COALESCE(SUM(CASE WHEN i.status = 'CONFIRMED' THEN il.quantity * il.unit_price ELSE 0 END), 0) as total_confirmed,
            COALESCE(SUM(CASE WHEN i.status = 'DRAFT' THEN il.quantity * il.unit_price ELSE 0 END), 0) as total_draft
        FROM invoice i
        JOIN invoice_line il ON i.id = il.invoice_id
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                totals.setTotalPaid(rs.getBigDecimal("total_paid"));
                totals.setTotalConfirmed(rs.getBigDecimal("total_confirmed"));
                totals.setTotalDraft(rs.getBigDecimal("total_draft"));
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL Q3: " + e.getMessage());
            e.printStackTrace();
        }

        return totals;
    }

    public Double computeWeightedTurnover() {
        double weightedTurnover = 0.0;

        String sql = """
        SELECT
            COALESCE(SUM(il.quantity * il.unit_price *
                CASE i.status
                    WHEN 'PAID' THEN 1.0
                    WHEN 'CONFIRMED' THEN 0.5
                    WHEN 'DRAFT' THEN 0.0
                END
            ), 0) AS weighted_turnover
        FROM invoice i
        JOIN invoice_line il ON i.id = il.invoice_id
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                weightedTurnover = rs.getDouble("weighted_turnover");
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL Q4: " + e.getMessage());
            e.printStackTrace();
        }

        return weightedTurnover;
    }

    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() {
        List<InvoiceTaxSummary> results = new ArrayList<>();

        String sql = """
        SELECT i.id, i.customer_name, i.status,
            COALESCE(SUM(il.quantity * il.unit_price), 0) AS total_ht,
            ROUND(COALESCE(SUM(il.quantity * il.unit_price), 0) * t.rate / 100, 2) AS total_tva,
            ROUND(COALESCE(SUM(il.quantity * il.unit_price), 0) * (1 + t.rate / 100), 2) AS total_ttc
        FROM invoice i
        JOIN invoice_line il ON i.id = il.invoice_id
        CROSS JOIN (
            SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1
        ) t
        GROUP BY i.id, i.customer_name, i.status, t.rate
        ORDER BY i.id
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InvoiceTaxSummary summary = new InvoiceTaxSummary();
                summary.setId(rs.getInt("id"));
                summary.setCustomerName(rs.getString("customer_name"));
                summary.setStatus(InvoiceStatus.valueOf(rs.getString("status")));
                summary.setTotalHt(rs.getBigDecimal("total_ht"));
                summary.setTotalTva(rs.getBigDecimal("total_tva"));
                summary.setTotalTtc(rs.getBigDecimal("total_ttc"));

                results.add(summary);
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL Q5-A: " + e.getMessage());
            e.printStackTrace();
        }

        return results;
    }

    public BigDecimal computeWeightedTurnoverTtc() {
        BigDecimal weightedTurnoverTtc = BigDecimal.ZERO;

        String sql = """
        SELECT
            ROUND(
                COALESCE(SUM(
                    il.quantity * il.unit_price * (1 + t.rate / 100) *
                    CASE i.status
                        WHEN 'PAID' THEN 1.0
                        WHEN 'CONFIRMED' THEN 0.5
                        WHEN 'DRAFT' THEN 0.0
                    END
                ), 0), 2
            ) AS weighted_turnover_ttc
        FROM invoice i
        JOIN invoice_line il ON i.id = il.invoice_id
        CROSS JOIN (
            SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1
        ) t
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                weightedTurnoverTtc = rs.getBigDecimal("weighted_turnover_ttc");
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL Q5-B: " + e.getMessage());
            e.printStackTrace();
        }

        return weightedTurnoverTtc;
    }
}
