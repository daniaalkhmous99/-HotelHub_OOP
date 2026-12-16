package hotelhub.ui;

import java.time.LocalDate;

import hotelhub.model.*;
import hotelhub.notification.*;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.repository.*;
import hotelhub.service.*;

public class TestCreate {
    public static void main(String[] args) {
        Room room201 = new DoubleRoom(201, RoomStatus.AVAILABLE);
        Room room302 = new SuiteRoom(302, RoomStatus.MAINTENANCE);

        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new AuditLogListener(new InMemoryAuditLog()));

        BookingService service = new BookingService(new InMemoryBookingRepository(),
                new PriceService(new StandardPricingPolicy()), publisher);

        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), null, MembershipLevel.REGULAR);

        // existing booking: 10-13 March
        service.createBooking(new BookingBuilder().guest(guest).room(room201)
                .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13)).build());

        // L1: 12-14 March -> rejected
        try {
            service.createBooking(new BookingBuilder().guest(guest).room(room201)
                    .dates(LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14)).build());
        } catch (Exception e) {
            System.out.println("L1: " + e.getMessage());
        }

        // L2: 13-15 March -> accepted
        service.createBooking(new BookingBuilder().guest(guest).room(room201)
                .dates(LocalDate.of(2026, 3, 13), LocalDate.of(2026, 3, 15)).build());
        System.out.println("L2: accepted");

        // L3: room 302 under maintenance -> rejected
        try {
            service.createBooking(new BookingBuilder().guest(guest).room(room302)
                    .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12)).build());
        } catch (Exception e) {
            System.out.println("L3: " + e.getMessage());
        }
    }
}