package hotelhub.model;

import java.time.LocalDate;

import hotelhub.payment.PaymentGateway;
import hotelhub.state.BookingState;
import hotelhub.state.PendingState;

public class Booking {

    private int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;   // optional text

    private Money totalPrice;
    private String transactionId;           // set when the payment succeeds
    private PaymentGateway paymentGateway;  // the provider that took the payment
    private Money refundedAmount = new Money("0");
    private BookingState state = new PendingState();

    public Booking(Guest guest, Room room, DateRange dates, boolean extraBed,
                   boolean airportPickup, boolean lateCheckout, String specialRequests) {
        this.guest = guest;
        this.room = room;
        this.dates = dates;
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests;
    }

    // ----- actions: the current state decides what is allowed -----

    public void pay(PaymentGateway gateway) {
        state.pay(this, gateway);
    }

    public void checkIn(LocalDate today) {
        state.checkIn(this, today);
    }

    public void checkOut() {
        state.checkOut(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void markNoShow(LocalDate today) {
        state.markNoShow(this, today);
    }

    // ----- undo actions (used by the Command pattern) -----

    public void undoCreate() {
        state.undoCreate(this);
    }

    public void undoCheckIn() {
        state.undoCheckIn(this);
    }

    public void undoCheckOut() {
        state.undoCheckOut(this);
    }

    public void undoCancel() {
        state.undoCancel(this);
    }

    // ----- getters and setters -----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public DateRange getDates() { return dates; }

    public boolean hasExtraBed() { return extraBed; }
    public boolean hasAirportPickup() { return airportPickup; }
    public boolean hasLateCheckout() { return lateCheckout; }
    public String getSpecialRequests() { return specialRequests; }

    public Money getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Money totalPrice) { this.totalPrice = totalPrice; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public PaymentGateway getPaymentGateway() { return paymentGateway; }
    public void setPaymentGateway(PaymentGateway paymentGateway) { this.paymentGateway = paymentGateway; }

    public Money getRefundedAmount() { return refundedAmount; }
    public void setRefundedAmount(Money refundedAmount) { this.refundedAmount = refundedAmount; }

    public BookingState getState() { return state; }
    public void setState(BookingState state) { this.state = state; }

    public BookingStatus getStatus() {
        return state.getStatus();
    }

    // does this booking keep its room reserved?
    public boolean blocksRoom() {
        return state.blocksRoom();
    }
}