package hotelhub.ui;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CommandHistory;
import hotelhub.model.Booking;
import hotelhub.model.BookingBuilder;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import hotelhub.model.Room;
import hotelhub.repository.AuditLog;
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
        runRoomRules();
        runLifecycle();
        runUndo();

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

    // ----- Rooms: L1 to L4 and L8 -----

    private void runRoomRules() {
        System.out.println();
        System.out.println("===== ROOMS AND RULES =====");
        HotelSystem system = systemFactory.create(fixedClock());
        Guest guest = guest("Ahmad", MembershipLevel.REGULAR);

        // room 201 is booked 10-13 March
        book(system, guest, 201, date(2026, 3, 10), date(2026, 3, 13), false, false, false);

        // L1: 12-14 March overlaps
        String l1 = tryBook(system, guest, 201, date(2026, 3, 12), date(2026, 3, 14));
        check("L1", "Room 201 booked 10-13 March, new booking 12-14 March", "REJECTED", l1);

        // L2: 13-15 March starts on the check-out day
        String l2 = tryBook(system, guest, 201, date(2026, 3, 13), date(2026, 3, 15));
        check("L2", "Room 201 booked 10-13 March, new booking 13-15 March", "ACCEPTED", l2);

        // L3: room 302 is under maintenance
        String l3 = tryBook(system, guest, 302, date(2026, 3, 10), date(2026, 3, 12));
        check("L3", "Book room 302 (MAINTENANCE in rooms.txt)", "REJECTED", l3);

        // L4: check in a PENDING booking
        Booking pending = book(system, guest, 101, date(2026, 3, 10), date(2026, 3, 12),
                false, false, false);
        String l4 = "ACCEPTED";
        try {
            system.getBookingService().checkIn(pending.getId());
        } catch (RuntimeException e) {
            l4 = "REJECTED";
            System.out.println("       message : " + e.getMessage());
        }
        check("L4", "Check in a PENDING booking", "REJECTED", l4);

        // L8: an invalid email
        String l8 = "ACCEPTED";
        try {
            new Email("ahmad.mail.com");
        } catch (RuntimeException e) {
            l8 = "REJECTED";
            System.out.println("       message : " + e.getMessage());
        }
        check("L8", "Create a guest with the email ahmad.mail.com", "REJECTED", l8);
    }

    // ----- Lifecycle: L5, L6 and L7 -----

    private void runLifecycle() {
        System.out.println();
        System.out.println("===== LIFECYCLE =====");
        // today is the check-in date, so the check-in is allowed
        HotelSystem system = systemFactory.create(fixedClock(date(2026, 3, 10)));
        BookingService service = system.getBookingService();
        Room room = system.getRoomRepository().findByNumber(101);

        // L7: the guest has no phone number, so the email is sent and no SMS
        Booking booking = book(system, guest("Ahmad", MembershipLevel.REGULAR), 101,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        System.out.println("       (L7: look above, there is an [EMAIL] line and no [SMS] line)");

        // L5: book -> pay -> check in -> check out
        service.pay(booking.getId());
        service.checkIn(booking.getId());
        service.checkOut(booking.getId());
        check("L5", "Full flow: book, pay, check in, check out",
                "CHECKED_OUT, room DIRTY, tasks 1",
                booking.getStatus() + ", room " + room.getStatus() + ", tasks "
                        + system.getHousekeepingService().listTasks().size());

        // the audit log records every step
        long steps = system.getAuditLog().getEntries().stream()
                .filter(entry -> entry.startsWith("Booking #1")).count();
        check("L5-audit", "Every step is recorded in the audit log", "4 entries", steps + " entries");

        // L6: housekeeping cleans the room
        system.getHousekeepingService().markCleaned(101);
        check("L6", "Housekeeping marks the room as cleaned", "room AVAILABLE, task completed",
                "room " + room.getStatus() + ", task "
                        + (system.getHousekeepingService().listTasks().get(0).isCompleted()
                                ? "completed" : "pending"));
    }

    // ----- Undo and redo: U1, U2 and U3 -----

    private void runUndo() {
        System.out.println();
        System.out.println("===== UNDO AND REDO =====");
        HotelSystem system = systemFactory.create(fixedClock(date(2026, 3, 10)));
        BookingService service = system.getBookingService();
        CommandHistory history = system.getCommandHistory();
        Room room = system.getRoomRepository().findByNumber(101);

        Booking booking = book(system, guest("Ahmad", MembershipLevel.REGULAR), 101,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        service.pay(booking.getId());
        history.execute(new CheckInCommand(service, booking.getId()));
        history.execute(new CheckOutCommand(service, system.getHousekeepingService(), booking.getId()));

        // U1: undo the check-out (before cleaning)
        history.undo();
        check("U1", "Undo the check-out", "CHECKED_IN, room OCCUPIED, tasks 0",
                booking.getStatus() + ", room " + room.getStatus() + ", tasks "
                        + system.getHousekeepingService().listTasks().size());

        // U2: redo
        history.redo();
        check("U2", "Redo after U1", "CHECKED_OUT, room DIRTY, tasks 1",
                booking.getStatus() + ", room " + room.getStatus() + ", tasks "
                        + system.getHousekeepingService().listTasks().size());

        // U3: cancel P1 on 1 March (refund paid), then undo
        HotelSystem system3 = systemFactory.create(fixedClock(date(2026, 3, 1)));
        CommandHistory history3 = system3.getCommandHistory();
        Booking p1 = book(system3, guest("Sara", MembershipLevel.REGULAR), 102,
                date(2026, 3, 10), date(2026, 3, 13), false, false, false);
        system3.getBookingService().pay(p1.getId());
        CancelBookingCommand cancel = new CancelBookingCommand(system3.getBookingService(), p1.getId());
        history3.execute(cancel);

        String u3 = "ALLOWED";
        String message = "";
        try {
            history3.undo();
        } catch (RuntimeException e) {
            u3 = "REFUSED";
            message = e.getMessage();
        }
        check("U3", "Cancel P1 on 1 March (refund " + cancel.getRefund() + " paid), then undo",
                "REFUSED", u3);
        System.out.println("       message : " + message);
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

    // tries to create a booking and reports if it was accepted or rejected
    private String tryBook(HotelSystem system, Guest guest, int roomNumber, LocalDate checkIn,
                           LocalDate checkOut) {
        try {
            book(system, guest, roomNumber, checkIn, checkOut, false, false, false);
            return "ACCEPTED";
        } catch (RuntimeException e) {
            System.out.println("       message : " + e.getMessage());
            return "REJECTED";
        }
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