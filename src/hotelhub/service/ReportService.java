package hotelhub.service;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Set;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Money;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;

public class ReportService {

    // the statuses that count as revenue
    private static final Set<BookingStatus> REVENUE_STATUSES = EnumSet.of(
            BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.CHECKED_OUT);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public ReportService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    public String buildReport(YearMonth month) {
        return "MONTHLY REPORT " + month + "\n"
                + "Occupancy rate : " + occupancyRate(month) + "%\n"
                + "Revenue        : " + revenue(month) + "\n";
    }

    public void printReport(YearMonth month) {
        System.out.print(buildReport(month));
    }

    public void exportReport(YearMonth month, String fileName) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(buildReport(month));
        }
    }

    // booked room-nights / (number of rooms x days in the month), as a percentage
    private BigDecimal occupancyRate(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate nextMonthStart = month.plusMonths(1).atDay(1);

        long bookedNights = 0;
        for (Booking booking : bookingRepository.findAll()) {
            if (booking.blocksRoom()) {
                LocalDate checkIn = booking.getDates().getCheckIn();
                LocalDate checkOut = booking.getDates().getCheckOut();
                // only the nights that fall inside this month
                LocalDate from = checkIn.isBefore(monthStart) ? monthStart : checkIn;
                LocalDate to = checkOut.isAfter(nextMonthStart) ? nextMonthStart : checkOut;
                if (from.isBefore(to)) {
                    bookedNights += ChronoUnit.DAYS.between(from, to);
                }
            }
        }

        long availableNights = (long) roomRepository.findAll().size() * month.lengthOfMonth();
        if (availableNights == 0) {
            return new BigDecimal("0.00");
        }
        return BigDecimal.valueOf(bookedNights * 100)
                .divide(BigDecimal.valueOf(availableNights), 2, RoundingMode.HALF_UP);
    }

    // sum of the totals of CONFIRMED, CHECKED_IN and CHECKED_OUT bookings, minus refunds
    private Money revenue(YearMonth month) {
        Money total = new Money("0");
        Money refunds = new Money("0");

        for (Booking booking : bookingRepository.findAll()) {
            boolean inMonth = YearMonth.from(booking.getDates().getCheckIn()).equals(month);
            if (inMonth) {
                if (REVENUE_STATUSES.contains(booking.getStatus())) {
                    total = total.plus(booking.getTotalPrice());
                }
                refunds = refunds.plus(booking.getRefundedAmount());
            }
        }
        return total.minus(refunds).rounded();
    }
}