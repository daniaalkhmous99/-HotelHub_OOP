package hotelhub.ui;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import com.thirdparty.PayFastClient;

import hotelhub.command.*;
import hotelhub.model.*;
import hotelhub.notification.*;
import hotelhub.payment.PayFastAdapter;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.refund.*;
import hotelhub.repository.*;
import hotelhub.service.*;

public class TestUndo {

    private static BookingService newService(BookingEventPublisher publisher, LocalDate today) {
        ZoneId zone = ZoneId.systemDefault();
        Clock clock = Clock.fixed(today.atStartOfDay(zone).toInstant(), zone);
        RefundCalculator calculator = new RefundCalculator(List.of(
                new GoldRefundPolicy(), new FullRefundPolicy(),
                new HalfRefundPolicy(), new NoRefundPolicy()));
        return new BookingService(new InMemoryBookingRepository(),
                new PriceService(new StandardPricingPolicy()), publisher,
                new PayFastAdapter(new PayFastClient(), "key"), calculator, clock);
    }

    private static Booking newBooking(Room room) {
        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), null, MembershipLevel.REGULAR);
        return new BookingBuilder().guest(guest).room(room)
                .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13)).build();
    }

    public static void main(String[] args) {
        // ---------- U1 and U2: check-out, undo, redo (today = 10 March) ----------
        InMemoryHousekeepingTaskRepository tasks = new InMemoryHousekeepingTaskRepository();
        InMemoryAuditLog audit = new InMemoryAuditLog();
        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new HousekeepingListener(tasks));
        publisher.subscribe(new AuditLogListener(audit));

        BookingService service = newService(publisher, LocalDate.of(2026, 3, 10));
        HousekeepingService housekeeping = new HousekeepingService(tasks);
        CommandHistory history = new CommandHistory(audit);

        Room room = new SingleRoom(101, RoomStatus.AVAILABLE);
        Booking booking = newBooking(room);
        history.execute(new CreateBookingCommand(service, booking));
        int id = booking.getId();
        service.pay(id);
        history.execute(new CheckInCommand(service, id));
        history.execute(new CheckOutCommand(service, housekeeping, id));
        System.out.println("After check-out: " + booking.getStatus() + " " + room.getStatus()
                + " tasks=" + tasks.findAll().size());

        history.undo();
        System.out.println("U1: " + booking.getStatus() + " " + room.getStatus()
                + " tasks=" + tasks.findAll().size());

        history.redo();
        System.out.println("U2: " + booking.getStatus() + " " + room.getStatus()
                + " tasks=" + tasks.findAll().size());

        // ---------- U3: cancel with a paid refund, then undo (today = 1 March) ----------
        InMemoryAuditLog audit2 = new InMemoryAuditLog();
        BookingEventPublisher publisher2 = new BookingEventPublisher();
        publisher2.subscribe(new AuditLogListener(audit2));

        BookingService service2 = newService(publisher2, LocalDate.of(2026, 3, 1));
        CommandHistory history2 = new CommandHistory(audit2);

        Booking p1 = newBooking(new SingleRoom(102, RoomStatus.AVAILABLE));
        history2.execute(new CreateBookingCommand(service2, p1));
        service2.pay(p1.getId());
        CancelBookingCommand cancel = new CancelBookingCommand(service2, p1.getId());
        history2.execute(cancel);
        System.out.println("Refund: " + cancel.getRefund());

        try {
            history2.undo();
        } catch (Exception e) {
            System.out.println("U3: " + e.getMessage());
        }
    }
}