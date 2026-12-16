package hotelhub.ui;

import hotelhub.model.HousekeepingTask;
import hotelhub.service.HousekeepingService;

public class HousekeepingMenu {

    private final ConsoleInput input;
    private final HousekeepingService housekeepingService;

    public HousekeepingMenu(ConsoleInput input, HousekeepingService housekeepingService) {
        this.input = input;
        this.housekeepingService = housekeepingService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== HOUSEKEEPING =====");
            System.out.println("1. List my tasks");
            System.out.println("2. Mark a room as cleaned");
            System.out.println("0. Back");
            int choice = input.readInt("Choose: ");

            // every error from the system is caught here and shown as a clear message
            try {
                switch (choice) {
                    case 1: listTasks(); break;
                    case 2: markCleaned(); break;
                    case 0: running = false; break;
                    default: System.out.println("Unknown option.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void listTasks() {
        if (housekeepingService.listTasks().isEmpty()) {
            System.out.println("No tasks.");
        }
        for (HousekeepingTask task : housekeepingService.listTasks()) {
            System.out.println(task);
        }
    }

    private void markCleaned() {
        int roomNumber = input.readInt("Room number: ");
        housekeepingService.markCleaned(roomNumber);
        System.out.println("Room " + roomNumber + " is cleaned and available again.");
    }
}