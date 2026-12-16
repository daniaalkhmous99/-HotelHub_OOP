package hotelhub.ui;

public class MainMenu {

    private final ConsoleInput input;
    private final ReceptionistMenu receptionistMenu;
    private final HousekeepingMenu housekeepingMenu;
    private final ManagerMenu managerMenu;

    public MainMenu(ConsoleInput input, ReceptionistMenu receptionistMenu,
                    HousekeepingMenu housekeepingMenu, ManagerMenu managerMenu) {
        this.input = input;
        this.receptionistMenu = receptionistMenu;
        this.housekeepingMenu = housekeepingMenu;
        this.managerMenu = managerMenu;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== HOTELHUB - Nablus Grand Hotel =====");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("0. Exit");
            int choice = input.readInt("Choose your role: ");

            switch (choice) {
                case 1: receptionistMenu.run(); break;
                case 2: housekeepingMenu.run(); break;
                case 3: managerMenu.run(); break;
                case 0: running = false; break;
                default: System.out.println("Unknown option.");
            }
        }
        System.out.println("Goodbye.");
    }
}