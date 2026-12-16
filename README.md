# HotelHub

Advanced Software Engineering - Final Project
An-Najah National University

HotelHub is a hotel booking system for Nablus Grand Hotel, written in Java 17 as a clean
object-oriented rebuild of a legacy system. It follows the SOLID principles and uses the
design patterns required by the project.

## Requirements

- Java 17 or newer
- No external libraries and no database (all storage is in memory)

## Build and run

Run all commands from the project root folder (the folder that contains `src` and `rooms.txt`).

### From the command line

```
javac -d bin -sourcepath src src/hotelhub/ui/Main.java
java -cp bin hotelhub.ui.Main
```

### From Eclipse

1. Import the project (File > Import > Existing Projects into Workspace).
2. Right-click `src/hotelhub/ui/Main.java` > Run As > Java Application.

`rooms.txt` must stay in the project root, because the rooms are loaded from it at startup.

## Using the console menu

The main menu has three roles and one extra option:

1. **Receptionist**: list rooms and bookings, create a booking, pay, check in, check out,
   cancel, mark no-show, undo and redo.
2. **Housekeeping**: list cleaning tasks and mark a room as cleaned.
3. **Manager**: switch the pricing policy (Standard / Ramadan Offer), switch the payment
   provider (PayFast / GlobalPay), and print and export the monthly report (`report.txt`).
4. **Run acceptance scenarios**: runs every scenario of Appendix A and prints the actual
   result next to the expected one.

Dates are typed as `yyyy-MM-dd`, for example `2026-03-10`.

## Project structure

| Package | Content |
|---|---|
| `hotelhub.model` | Room types, Guest, Booking, BookingBuilder, value objects (Money, Email, DateRange), enums |
| `hotelhub.exception` | Custom exceptions |
| `hotelhub.factory` | Room factories and RoomLoader (reads `rooms.txt`) |
| `hotelhub.pricing` | Pricing policies and the price decorators |
| `hotelhub.refund` | Refund policies and RefundCalculator |
| `hotelhub.payment` | PaymentGateway and the two adapters |
| `hotelhub.state` | Booking states |
| `hotelhub.notification` | Booking events, listeners and senders |
| `hotelhub.repository` | Repository interfaces with in-memory implementations, audit log |
| `hotelhub.service` | BookingService, PriceService, HousekeepingService, ReportService |
| `hotelhub.command` | Receptionist commands and CommandHistory |
| `hotelhub.ui` | Main (composition root), menus and the acceptance scenario runner |
| `com.thirdparty` | The two payment SDKs (provided, not modified) |

## Design patterns

| Feature | Pattern | Main classes |
|---|---|---|
| Room creation | Factory Method | `RoomFactory`, `SingleRoomFactory`, `DoubleRoomFactory`, `SuiteRoomFactory`, `RoomLoader` |
| Booking creation | Builder | `BookingBuilder` |
| Pricing and refund rules | Strategy | `PricingPolicy`, `RefundPolicy` |
| Extras | Decorator | `PriceCalculator`, `PriceDecorator`, the three extras |
| Payment providers | Adapter | `PaymentGateway`, `PayFastAdapter`, `GlobalPayAdapter` |
| Booking lifecycle | State | `BookingState` and its state classes |
| Notifications | Observer | `BookingListener`, `BookingEventPublisher` |
| Receptionist actions with undo | Command | `Command`, `CommandHistory` and the four commands |

## Design notes

- Only `Main` creates the concrete objects (repositories, senders, adapters, SDK clients).
  All services receive their dependencies through the constructor.
- A `java.time.Clock` is injected, so date rules can be demonstrated on any date.
- All money uses `BigDecimal`. Rounding is done once, on the final result (HALF_UP).
- The payment SDK error codes and exceptions stay inside the adapters.

## Notes

- Everything runs in memory: data is lost when the program stops.
- The payment SDKs in `com.thirdparty` are the provided classes and were not modified.HotelHub_OOP
Hotel Management System – Advanced Software Engineering
