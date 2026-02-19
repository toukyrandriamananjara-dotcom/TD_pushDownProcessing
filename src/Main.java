import java.math.BigDecimal;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DataRetriever dataRetriever = new DataRetriever();


//        System.out.println("Q2 - findConfirmedAndPaidInvoiceTotals() :");
//        List<InvoiceTotal> confirmedPaidInvoices = dataRetriever.findConfirmedAndPaidInvoiceTotals();
//        for (InvoiceTotal invoice : confirmedPaidInvoices) {
//            System.out.println(invoice);
//        }
//
//        System.out.println("Q3 - Totaux cumulés par statut :");
//        InvoiceStatusTotals statusTotals = dataRetriever.computeStatusTotals();
//        System.out.println(statusTotals);
//
//        System.out.println("Q4 - Chiffre d'affaires pondéré :");
//        Double weightedTurnover = dataRetriever.computeWeightedTurnover();
//        System.out.printf("%.2f%n", weightedTurnover);
//
//        System.out.println("Q5-A - Totaux HT, TVA et TTC par facture :");
//        List<InvoiceTaxSummary> taxSummaries = dataRetriever.findInvoiceTaxSummaries();
//        for (InvoiceTaxSummary summary : taxSummaries) {
//            System.out.println(summary);
//        }

        System.out.println("Q5-B - Chiffre d'affaires TTC pondéré :");
        BigDecimal weightedTurnoverTtc = dataRetriever.computeWeightedTurnoverTtc();
        System.out.printf("%.2f%n", weightedTurnoverTtc);
    }
}