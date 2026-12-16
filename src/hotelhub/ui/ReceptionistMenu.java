package hotelhub.ui;

import java.time.LocalDate;

import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CommandHistory;
import hotelhub.command.CreateBookingCommand;
import hotelhub.exception.InvalidBookingException;
import hotelhub.model.Booking;
import hotelhub.model.BookingBuilder;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Room;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;

public class ReceptionistMenu {

    private final ConsoleInput input;
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final CommandHistory history;

    public ReceptionistMenu(ConsoleInput input, BookingService bookingService,
                            HousekeepingService housekeepingService, RoomRepository roomRepository,
                            BookingRepository bookingRepository, CommandHistory history) {
        this.input = input;
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.history = history;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== RECEPTIONIST =====");
            System.out.println("1. List rooms");
            System.out.println("2. List bookings");
            System.out.println("3. Create booking");
            System.out.println("4. Pay booking");
            System.out.println("5. Check in");
            System.out.println("6. Check out");
            System.out.println("7. Cancel booking");
            System.out.println("8. Mark no-show");
            System.out.println("9. Undo");
            System.out.println("10. Redo");
            System.out.println("0. Back");
            int choice = input.readInt("Choose: ");

            // every error from the system is caught here and shown as a clear message
            try {
                switch (choice) {
                    case 1: listRooms(); break;
                    case 2: listBookings(); break;
                    case 3: createBooking(); break;
                    case 4: pay(); break;
                    case 5: checkIn(); break;
                    case 6: checkOut(); break;
                    case 7: cancel(); break;
                    case 8: noShow(); break;
                    case 9: undo(); break;
                    case 10: redo(); break;
                    case 0: running = false; break;
                    default: System.out.println("Unknown option.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void listRooms() {
        for (Room room : roomRepository.findAll()) {
            System.out.println(room.getTypeName() + " " + room.getNumber() + " - " + room.getStatus());
        }
    }

    private void listBookings() {
        if (bookingRepository.findAll().isEmpty()) {
            System.out.println("No bookings yet.");
        }
        for (Booking booking : bookingRepository.findAll()) {
            System.out.println("#" + booking.getId() + " | " + booking.getGuest().getName()
                    + " | room " + booking.getRoom().getNumber()
                    + " | " + booking.getDates()
                    + " | total " + booking.getTotalPrice()
                    + " | " + booking.getStatus());
        }
    }

    private void createBooking() {
        // guest
        String name = input.readText("Guest name: ");
        Email email = new Email(input.readText("Guest email: "));   // invalid email -> exception
        String phone = input.readText("Phone (press Enter to skip): ");
        if (phone.isEmpty()) {
            phone = null;
        }
        MembershipLevel level = readLevel();
        Guest guest = new Guest(name, email, phone, level);

        // room and dates
        int roomNumber = input.readInt("Room number: ");
        Room room = roomRepository.findByNumber(roomNumber);
        if (room == null) {
            throw new InvalidBookingException("Room " + roomNumber + " does not exist");
        }
        LocalDate checkIn = input.readDate("Check-in");
        LocalDate checkOut = input.readDate("Check-out");

        // optional extras
        BookingBuilder builder = new BookingBuilder().guest(guest).room(room).dates(checkIn, checkOut);
        if (input.readYesNo("Extra bed?")) {
            builder.withExtraBed();
        }
        if (input.readYesNo("Airport pickup?")) {
            builder.withAirportPickup();
        }
        if (input.readYesNo("Late checkout?")) {
            builder.withLateCheckout();
        }
        String requests = input.readText("Special requests (press Enter to skip): ");
        if (!requests.isEmpty()) {
            builder.specialRequests(requests);
        }

        Booking booking = builder.build();
        history.execute(new CreateBookingCommand(bookingService, booking));
        System.out.println("Booking #" + booking.getId() + " created. Total: " + booking.getTotalPrice()
                + " USD. Status: " + booking.getStatus());
    }

    private MembershipLevel readLevel() {
        while (true) {
            String text = input.readText("Membership (REGULAR / SILVER / GOLD): ").toUpperCase();
            try {
                return MembershipLevel.valueOf(text);
            } catch (IllegalArgumentException e) {
                System.out.println("Please choose REGULAR, SILVER or GOLD.");
            }
        }
    }

    private void pay() {
        int id = input.readInt("Booking number: ");
        bookingService.pay(id);   // a declined payment throws, and the booking stays PENDING
        System.out.println("Payment succeeded. Booking #" + id + " is now "
                + bookingService.findBooking(id).getStatus());
    }

    private void checkIn() {
        int id = input.readInt("Booking number: ");
        history.execute(new CheckInCommand(bookingService, id));
        System.out.println("Booking #" + id + " is now " + bookingService.findBooking(id).getStatus());
    }

    private void checkOut() {
        int id = input.readInt("Booking number: ");
        history.execute(new CheckOutCommand(bookingService, housekeepingService, id));
        System.out.println("Booking #" + id + " is now " + bookingService.findBooking(id).getStatus());
    }

    private void cancel() {
        int id = input.readInt("Booking number: ");
        CancelBookingCommand command = new CancelBookingCommand(bookingService, id);
        history.execute(command);
        System.out.println("Booking #" + id + " cancelled. Refund: " + command.getRefund() + " USD");
    }

    private void noShow() {
        int id = input.readInt("Booking number: ");
        bookingService.markNoShow(id);
        System.out.println("Booking #" + id + " is now " + bookingService.findBooking(id).getStatus());
    }

    private void undo() {
        history.undo();
        System.out.println("Last action undone.");
    }

    private void redo() {
        history.redo();
        System.out.println("Last action redone.");
    }
}