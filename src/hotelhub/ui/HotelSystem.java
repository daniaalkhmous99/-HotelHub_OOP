package hotelhub.ui;

import hotelhub.command.CommandHistory;
import hotelhub.payment.PaymentGateway;
import hotelhub.pricing.PricingPolicy;
import hotelhub.repository.AuditLog;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.PriceService;
import hotelhub.service.ReportService;

// holds one complete, ready-to-use hotel system
public class HotelSystem {

    private final BookingService bookingService;
    private final PriceService priceService;
    private final HousekeepingService housekeepingService;
    private final ReportService reportService;
    private final CommandHistory commandHistory;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final AuditLog auditLog;
    private final PricingPolicy standardPolicy;
    private final PricingPolicy ramadanPolicy;
    private final PaymentGateway payFast;
    private final PaymentGateway globalPay;

    public HotelSystem(BookingService bookingService, PriceService priceService,
                       HousekeepingService housekeepingService, ReportService reportService,
                       CommandHistory commandHistory, RoomRepository roomRepository,
                       BookingRepository bookingRepository, AuditLog auditLog,
                       PricingPolicy standardPolicy, PricingPolicy ramadanPolicy,
                       PaymentGateway payFast, PaymentGateway globalPay) {
        this.bookingService = bookingService;
        this.priceService = priceService;
        this.housekeepingService = housekeepingService;
        this.reportService = reportService;
        this.commandHistory = commandHistory;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.auditLog = auditLog;
        this.standardPolicy = standardPolicy;
        this.ramadanPolicy = ramadanPolicy;
        this.payFast = payFast;
        this.globalPay = globalPay;
    }

    public BookingService getBookingService() { return bookingService; }
    public PriceService getPriceService() { return priceService; }
    public HousekeepingService getHousekeepingService() { return housekeepingService; }
    public ReportService getReportService() { return reportService; }
    public CommandHistory getCommandHistory() { return commandHistory; }
    public RoomRepository getRoomRepository() { return roomRepository; }
    public BookingRepository getBookingRepository() { return bookingRepository; }
    public AuditLog getAuditLog() { return auditLog; }
    public PricingPolicy getStandardPolicy() { return standardPolicy; }
    public PricingPolicy getRamadanPolicy() { return ramadanPolicy; }
    public PaymentGateway getPayFast() { return payFast; }
    public PaymentGateway getGlobalPay() { return globalPay; }
}