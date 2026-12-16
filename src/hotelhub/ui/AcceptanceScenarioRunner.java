package hotelhub.ui;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import hotelhub.model.Booking;
import hotelhub.model.BookingBuilder;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import hotelhub.model.Room;
import hotelhub.service.BookingService;

public class AcceptanceScenarioRunner {

    private final SystemFactory systemFactory;
    private int passed;
    private int total;

    public AcceptanceScenarioRunner(SystemFactory systemFactory) {
        this.systemFactory = systemFactory;
    }

    public void runAll() {
        passed = 0;
        total = 0;

        runPricing();
        runPayments();
        runRefunds();

        System.out.println();
        System.out.println("RESULT: " + passed + " of " + total + " scenarios passed");
    }

    // ----- Pricing: P1 to P5 -----

    private void runPricing() {
        System.out.println();
        System.out.println("===== PRICING =====");
        HotelSystem system = systemFactory.create(fixedClock());

        Booking p1 = book(system, guest("Ahmad", MembershipLevel.REGULAR), 101,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        check("P1", "REGULAR, Single, 3 nights, check-in 10 March", "174.00",
                p1.getTotalPrice().toString());

        Booking p2 = book(system, guest("Sara", MembershipLevel.SILVER), 201,
                date(2026, 11, 5), date(2026, 11, 7), true, false, false);
        check("P2", "SILVER, Double, 2 nights, check-in 5 November, extra bed", "231.42",
                p2.getTotalPrice().toString());

        Booking p3 = book(system, guest("Lina", MembershipLevel.GOLD), 301,
                date(2026, 7, 1), date(2026, 7, 9), false, true, true);
        check("P3", "GOLD, Suite, 8 nights, check-in 1 July, airport pickup + late checkout", "1702.56",
                p3.getTotalPrice().toString());

        // the manager switches to the Ramadan Offer
        system.getPriceService().setPolicy(system.getRamadanPolicy());

        Booking p4 = book(system, guest("Omar", MembershipLevel.REGULAR), 202,
                date(2026, 2, 15), date(2026, 2, 18), false, false, false);
        check("P4", "Ramadan Offer, REGULAR, Double, 3 nights, check-in 15 February", "266.22",
                p4.getTotalPrice().toString());

        // P2 was created under the Standard policy, so its price must not change
        check("P5", "P2 total checked again after switching to Ramadan Offer", "231.42",
                p2.getTotalPrice().toString());
    }

    // ----- Payments: Y1 to Y3 -----

    private void runPayments() {
        System.out.println();
        System.out.println("===== PAYMENTS =====");
        HotelSystem system = systemFactory.create(fixedClock());
        BookingService service = system.getBookingService();

        // the hotel starts with PayFast
        Booking p1 = book(system, guest("Ahmad", MembershipLevel.REGULAR), 101,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        service.pay(p1.getId());
        check("Y1", "Pay booking P1 with PayFast", "CONFIRMED", p1.getStatus().toString());

        Booking y2 = book(system, guest("Sara", MembershipLevel.REGULAR), 301,
                date(2026, 11, 1), date(2026, 11, 21), false, false, false);
        check("Y2-total", "REGULAR, Suite, 20 nights, check-in 1 November", "3784.50",
                y2.getTotalPrice().toString());

        // pay with GlobalPay: declined because of its limit
        service.setGateway(system.getGlobalPay());
        String message = "no error";
        try {
            service.pay(y2.getId());
        } catch (RuntimeException e) {
            message = e.getMessage();
        }
        String result = message.equals("no error") ? "paid" : "DECLINED";
        check("Y2", "Pay the Suite booking with GlobalPay", "DECLINED, status PENDING",
                result + ", status " + y2.getStatus());
        System.out.println("       message : " + message);

        // the manager switches the provider to PayFast and pays again
        service.setGateway(system.getPayFast());
        service.pay(y2.getId());
        check("Y3", "Switch to PayFast and pay the Suite booking again", "CONFIRMED",
                y2.getStatus().toString());
    }

    // ----- Cancellations and refunds: R1 to R5 -----

    private void runRefunds() {
        System.out.println();
        System.out.println("===== CANCELLATIONS AND REFUNDS =====");

        // booking P1 (paid, check-in 10 March) cancelled on different days
        refundOfP1("R1", "P1 cancelled on 1 March (9 days before)", date(2026, 3, 1), "174.00");
        refundOfP1("R2", "P1 cancelled on 6 March (4 days before)", date(2026, 3, 6), "87.00");
        refundOfP1("R3", "P1 cancelled on 9 March (1 day before)", date(2026, 3, 9), "0.00");

        // R4: P3 is a GOLD booking, cancelled 1 day before check-in (1 July)
        HotelSystem system4 = systemFactory.create(fixedClock(date(2026, 6, 30)));
        Booking p3 = book(system4, guest("Lina", MembershipLevel.GOLD), 301,
                date(2026, 7, 1), date(2026, 7, 9), false, true, true);
        system4.getBookingService().pay(p3.getId());
        Money refund4 = system4.getBookingService().cancel(p3.getId());
        check("R4", "P3 (GOLD) cancelled 1 day before check-in", "1702.56", refund4.toString());

        // R5: a PENDING (unpaid) booking
        HotelSystem system5 = systemFactory.create(fixedClock(date(2026, 3, 1)));
        Booking unpaid = book(system5, guest("Ahmad", MembershipLevel.REGULAR), 101,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        Money refund5 = system5.getBookingService().cancel(unpaid.getId());
        check("R5", "A PENDING (unpaid) booking is cancelled", "CANCELLED, refund 0.00",
                unpaid.getStatus() + ", refund " + refund5);
    }

    // pays booking P1 and cancels it on the given day, then checks the refund
    private void refundOfP1(String id, String scenario, LocalDate today, String expectedRefund) {
        HotelSystem system = systemFactory.create(fixedClock(today));
        Booking p1 = book(system, guest("Ahmad", MembershipLevel.REGULAR), 101,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        system.getBookingService().pay(p1.getId());
        Money refund = system.getBookingService().cancel(p1.getId());
        check(id, scenario, expectedRefund, refund.toString());
    }

    // ----- helpers -----

    private void check(String id, String scenario, String expected, String actual) {
        total++;
        boolean ok = expected.equals(actual);
        if (ok) {
            passed++;
        }
        System.out.println("[" + (ok ? "PASS" : "FAIL") + "] " + id + ": " + scenario);
        System.out.println("       expected: " + expected);
        System.out.println("       actual  : " + actual);
    }

    private Clock fixedClock() {
        return fixedClock(date(2026, 1, 1));
    }

    private Clock fixedClock(LocalDate today) {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(today.atStartOfDay(zone).toInstant(), zone);
    }

    private LocalDate date(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    private Guest guest(String name, MembershipLevel level) {
        return new Guest(name, new Email(name.toLowerCase() + "@mail.com"), null, level);
    }

    private Booking book(HotelSystem system, Guest guest, int roomNumber, LocalDate checkIn,
                         LocalDate checkOut, boolean extraBed, boolean airportPickup,
                         boolean lateCheckout) {
        Room room = system.getRoomRepository().findByNumber(roomNumber);
        BookingBuilder builder = new BookingBuilder().guest(guest).room(room).dates(checkIn, checkOut);
        if (extraBed) {
            builder.withExtraBed();
        }
        if (airportPickup) {
            builder.withAirportPickup();
        }
        if (lateCheckout) {
            builder.withLateCheckout();
        }
        return system.getBookingService().createBooking(builder.build());
    }
}