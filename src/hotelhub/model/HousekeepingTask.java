package hotelhub.model;

public class HousekeepingTask {

    private final int bookingId;
    private final Room room;
    private boolean completed;

    public HousekeepingTask(int bookingId, Room room) {
        this.bookingId = bookingId;
        this.room = room;
    }

    public int getBookingId() {
        return bookingId;
    }

    public Room getRoom() {
        return room;
    }

    public boolean isCompleted() {
        return completed;
    }

    // cleaning is done: the room becomes available again
    public void complete() {
        this.completed = true;
        room.setStatus(RoomStatus.AVAILABLE);
    }

    @Override
    public String toString() {
        return "Clean room " + room.getNumber() + " (booking #" + bookingId + ")"
                + (completed ? " - done" : " - pending");
    }
}