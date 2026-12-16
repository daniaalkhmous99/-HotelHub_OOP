package hotelhub.ui;

import java.io.IOException;
import java.time.YearMonth;

import hotelhub.payment.PaymentGateway;
import hotelhub.pricing.PricingPolicy;
import hotelhub.service.BookingService;
import hotelhub.service.PriceService;
import hotelhub.service.ReportService;

public class ManagerMenu {

    private static final String REPORT_FILE = "report.txt";

    private final ConsoleInput input;
    private final PriceService priceService;
    private final BookingService bookingService;
    private final ReportService reportService;
    private final PricingPolicy standardPolicy;
    private final PricingPolicy ramadanPolicy;
    private final PaymentGateway payFast;
    private final PaymentGateway globalPay;

    public ManagerMenu(ConsoleInput input, PriceService priceService, BookingService bookingService,
                       ReportService reportService, PricingPolicy standardPolicy,
                       PricingPolicy ramadanPolicy, PaymentGateway payFast, PaymentGateway globalPay) {
        this.input = input;
        this.priceService = priceService;
        this.bookingService = bookingService;
        this.reportService = reportService;
        this.standardPolicy = standardPolicy;
        this.ramadanPolicy = ramadanPolicy;
        this.payFast = payFast;
        this.globalPay = globalPay;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== MANAGER =====");
            System.out.println("1. Use Standard pricing");
            System.out.println("2. Use Ramadan Offer pricing");
            System.out.println("3. Use PayFast for payments");
            System.out.println("4. Use GlobalPay for payments");
            System.out.println("5. Monthly report");
            System.out.println("0. Back");
            int choice = input.readInt("Choose: ");

            // every error from the system is caught here and shown as a clear message
            try {
                switch (choice) {
                    case 1:
                        priceService.setPolicy(standardPolicy);
                        System.out.println("Standard pricing is active (new bookings only).");
                        break;
                    case 2:
                        priceService.setPolicy(ramadanPolicy);
                        System.out.println("Ramadan Offer is active (new bookings only).");
                        break;
                    case 3:
                        bookingService.setGateway(payFast);
                        System.out.println("Payments now go through PayFast.");
                        break;
                    case 4:
                        bookingService.setGateway(globalPay);
                        System.out.println("Payments now go through GlobalPay.");
                        break;
                    case 5:
                        monthlyReport();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Unknown option.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("ERROR: could not write the report file: " + e.getMessage());
            }
        }
    }

    private void monthlyReport() throws IOException {
        int year = input.readInt("Year (for example 2026): ");
        int month = input.readInt("Month (1-12): ");
        YearMonth yearMonth = YearMonth.of(year, month);   // an invalid month throws an exception

        System.out.println();
        reportService.printReport(yearMonth);
        reportService.exportReport(yearMonth, REPORT_FILE);
        System.out.println("Report saved to " + REPORT_FILE);
    }
}