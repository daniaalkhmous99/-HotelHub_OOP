package hotelhub.ui;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import com.thirdparty.PayFastClient;

import hotelhub.model.*;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.payment.PayFastAdapter;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.refund.*;
import hotelhub.repository.*;
import hotelhub.service.*;

public class TestReport {
    public static void main(String[] args) throws Exception {
        ZoneId zone = ZoneId.systemDefault();
        Clock clock = Clock.fixed(LocalDate.of(2026, 3, 1).atStartOfDay(zone).toInstant(), zone);

        InMemoryRoomRepository rooms = new InMemoryRoomRepository();
        Room room101 = new SingleRoom(101, RoomStatus.AVAILABLE);
        Room room201 = new DoubleRoom(201, RoomStatus.AVAILABLE);
        rooms.add(room101);
        rooms.add(room201);

        InMemoryBookingRepository bookings = new InMemoryBookingRepository();
        RefundCalculator calculator = new RefundCalculator(List.of(
                new GoldRefundPolicy(), new FullRefundPolicy(),
                new HalfRefundPolicy(), new NoRefundPolicy()));
        BookingService service = new BookingService(bookings,
                new PriceService(new StandardPricingPolicy()), new BookingEventPublisher(),
                new PayFastAdapter(new PayFastClient(), "key"), calculator, clock);

        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), null, MembershipLevel.REGULAR);

        Booking b1 = service.createBooking(new BookingBuilder().guest(guest).room(room101)
                .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13)).build());
        Booking b2 = service.createBooking(new BookingBuilder().guest(guest).room(room201)
                .dates(LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 22)).build());
        service.pay(b1.getId());
        service.pay(b2.getId());

        ReportService reports = new ReportService(bookings, rooms);
        reports.printReport(YearMonth.of(2026, 3));
        reports.exportReport(YearMonth.of(2026, 3), "report.txt");
    }
}
