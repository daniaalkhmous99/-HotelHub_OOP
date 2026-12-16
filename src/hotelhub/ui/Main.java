package hotelhub.ui;

import java.io.IOException;
import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;

import hotelhub.command.CommandHistory;
import hotelhub.factory.DoubleRoomFactory;
import hotelhub.factory.RoomFactory;
import hotelhub.factory.RoomLoader;
import hotelhub.factory.SingleRoomFactory;
import hotelhub.factory.SuiteRoomFactory;
import hotelhub.model.Room;
import hotelhub.notification.AuditLogListener;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.notification.ConsoleEmailSender;
import hotelhub.notification.ConsoleSmsSender;
import hotelhub.notification.EmailNotificationListener;
import hotelhub.notification.HousekeepingListener;
import hotelhub.notification.SmsNotificationListener;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.PaymentGateway;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.RamadanOfferPolicy;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.refund.FullRefundPolicy;
import hotelhub.refund.GoldRefundPolicy;
import hotelhub.refund.HalfRefundPolicy;
import hotelhub.refund.NoRefundPolicy;
import hotelhub.refund.RefundCalculator;
import hotelhub.repository.InMemoryAuditLog;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryHousekeepingTaskRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.PriceService;
import hotelhub.service.ReportService;

public class Main {

    public static void main(String[] args) {
        HotelSystem system = buildSystem(Clock.systemDefaultZone());

        // ----- menus -----
        ConsoleInput input = new ConsoleInput();
        ReceptionistMenu receptionistMenu = new ReceptionistMenu(input, system.getBookingService(),
                system.getHousekeepingService(), system.getRoomRepository(),
                system.getBookingRepository(), system.getCommandHistory());
        HousekeepingMenu housekeepingMenu = new HousekeepingMenu(input, system.getHousekeepingService());
        ManagerMenu managerMenu = new ManagerMenu(input, system.getPriceService(),
                system.getBookingService(), system.getReportService(),
                system.getStandardPolicy(), system.getRamadanPolicy(),
                system.getPayFast(), system.getGlobalPay());

        AcceptanceScenarioRunner scenarioRunner = new AcceptanceScenarioRunner(Main::buildSystem);
        new MainMenu(input, receptionistMenu, housekeepingMenu, managerMenu, scenarioRunner).run();
    }

    // builds a complete, fresh system. Only Main creates the concrete objects.
    private static HotelSystem buildSystem(Clock clock) {
        InMemoryBookingRepository bookingRepository = new InMemoryBookingRepository();
        InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
        InMemoryHousekeepingTaskRepository taskRepository = new InMemoryHousekeepingTaskRepository();
        InMemoryAuditLog auditLog = new InMemoryAuditLog();

        // ----- rooms: loaded from rooms.txt with the room factories -----
        Map<String, RoomFactory> factories = new HashMap<>();
        factories.put("SINGLE", new SingleRoomFactory());
        factories.put("DOUBLE", new DoubleRoomFactory());
        factories.put("SUITE", new SuiteRoomFactory());
        RoomLoader roomLoader = new RoomLoader(factories);
        try {
            for (Room room : roomLoader.load("rooms.txt")) {
                roomRepository.add(room);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read rooms.txt: " + e.getMessage());
        }

        // ----- observers -----
        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new EmailNotificationListener(new ConsoleEmailSender()));
        publisher.subscribe(new SmsNotificationListener(new ConsoleSmsSender()));
        publisher.subscribe(new HousekeepingListener(taskRepository));
        publisher.subscribe(new AuditLogListener(auditLog));

        // ----- payment providers (the hotel starts with PayFast) -----
        PaymentGateway payFast = new PayFastAdapter(new PayFastClient(), "payfast-key");
        PaymentGateway globalPay = new GlobalPayAdapter(new GlobalPayGateway(), "globalpay-token");

        // ----- pricing policies (the hotel starts with Standard) -----
        PricingPolicy standardPolicy = new StandardPricingPolicy();
        PricingPolicy ramadanPolicy = new RamadanOfferPolicy();

        // ----- refund policies: Gold is checked first -----
        RefundCalculator refundCalculator = new RefundCalculator(List.of(
                new GoldRefundPolicy(),
                new FullRefundPolicy(),
                new HalfRefundPolicy(),
                new NoRefundPolicy()));

        // ----- services -----
        PriceService priceService = new PriceService(standardPolicy);
        BookingService bookingService = new BookingService(bookingRepository, priceService,
                publisher, payFast, refundCalculator, clock);
        HousekeepingService housekeepingService = new HousekeepingService(taskRepository);
        ReportService reportService = new ReportService(bookingRepository, roomRepository);
        CommandHistory commandHistory = new CommandHistory(auditLog);

        return new HotelSystem(bookingService, priceService, housekeepingService, reportService,
                commandHistory, roomRepository, bookingRepository, auditLog,
                standardPolicy, ramadanPolicy, payFast, globalPay);
    }
}