# Gym Management System — Assignment #05 (SOLID Refactoring & Java Swing GUI)

- **Student Name:** Junaid Nawab
- **Registration Number:** 24P-3120
- **Course:** Software Design & Analysis (SDA) — BS (CS 9A), Fall-2026

## Packages & Classes
1. **`model` (20 files):**
   - **SOLID Interfaces & Strategies:** `Printable`, `Emailable`, `PaymentStrategy`, `CardPaymentStrategy`, `CashPaymentStrategy`, `WalletPaymentStrategy`, `NotificationDispatcher`, `ConsoleNotificationDispatcher`
   - **Domain & Billing Entities:** `Person` (abstract), `User`, `Staff`, `Trainer`, `Plan`, `Subscription`, `Payment`, `Invoice`, `Receipt`, `Notification`, `Attendance`, `Role`
2. **`service` (3 files):**
   - `BillingCalculator` (SRP discount, gross fee, and 10% tax calculations)
   - `GymService` (DIP constructor-injected coordinator + `Invoice[]` composition)
   - `SeedDataLoader` (preloads 4 plans, 2 trainers, and 4 sample members)
3. **`ui` (6 files):**
   - `MainWindow` (`JFrame` + `JMenuBar` + `JTabbedPane` with 5 screens and day advancement)
   - `DashboardPanel`, `MembersPanel`, `SubscriptionBillingPanel`, `CheckInTrainerPanel`, `NotificationsLogsPanel`
4. **`(default)` (1 file):**
   - `Main` (entry point wiring dependencies and launching the Swing GUI)

## How to Run the GUI
1. Open **Eclipse IDE** (`File > Import... > General > Existing Projects into Workspace`) and select `GymManagementSystem` (or compile via `javac -d bin src/model/*.java src/service/*.java src/ui/*.java src/Main.java`).
2. Run `src/Main.java` (`Ctrl + F11` or `java -cp bin Main`).

## SOLID Refactoring Summary
- **Single Responsibility (SRP):** Extracted pricing, loyalty discounts, and 10% tax calculations from `RegistrationController` into `service.BillingCalculator`; kept Swing UI classes strictly free of business logic.
- **Open/Closed (OCP):** Replaced `if/else` payment mode checks in `Payment` with `PaymentStrategy` (`CardPaymentStrategy`, `CashPaymentStrategy`) and proved extensibility by adding `WalletPaymentStrategy` without modifying `Payment` or `GymService`.
- **Interface Segregation (ISP):** Split monolithic document interface into `Printable` and `Emailable`; `Invoice` implements `Printable` only, while `Receipt` implements both `Printable` and `Emailable`.
- **Dependency Inversion (DIP):** Decoupled `GymService` from concrete console output via `NotificationDispatcher` injected through the `GymService` constructor in `Main.java`.
- **Liskov Substitution (LSP):** Verified that `User`, `Staff`, and `Trainer` safely substitute for `Person` in polymorphic `Person[]` collections.

## GUI Screenshots
- `screenshots/01_dashboard_polymorphism.png` — Dashboard metrics & `Person[]` runtime polymorphism
- `screenshots/02_members_registration.png` — Member directory & registration form
- `screenshots/03_subscriptions_billing.png` — Subscription billing (`CARD` / `CASH` / `WALLET`) & paid invoices
- `screenshots/04_checkin_trainers.png` — Member check-in & trainer capacity management
- `screenshots/05_notifications_logs.png` — Dispatched notifications & attendance logs