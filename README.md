<div align="center">

# Hussle Fitness — Gym Membership System

*A role-based Java desktop platform for gym membership management, session scheduling, attendance tracking, and payment processing.*

<p align="center">
  <img src="https://img.shields.io/badge/Java-17%2B-0A84FF?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17+" />
  <img src="https://img.shields.io/badge/UI-Java%20Swing-0A0E17?style=flat-square" alt="Java Swing" />
  <img src="https://img.shields.io/badge/Course-CSIT227%20OOP-1E293B?style=flat-square" alt="CSIT227 OOP" />
</p>

**Cebu Institute of Technology – University**  
**CSIT227 | Object-Oriented Programming | Capstone Project**  
**BSCS-2 (Group C)**

</div>

---

## Group Members

- **Ecarma, Kirsten Van B.**
- **Gabito, Khian F.**
- **Palang, Javen Shane C.**
- **Villarba, Neil Allen A.**
- **Zarate, James Philip Rex T.**

---

## Project Overview

**Hussle Fitness** is a Java-based desktop application featuring a Graphical User Interface (GUI) built to automate and streamline gym operations. Through this application, gym members can register for membership plans, book training sessions, and process payments, while trainers can manage their schedules and track attendance. Administrators have full oversight to manage users, membership plans, payments, and system reports.

The system is designed around the four core pillars of Object-Oriented Programming (OOP), supplemented by exception handling, CSV file persistence, and interactive GUI components ("Hussle Fitness" dark-athletic theme).

### Implementation Status

| Module | Status |
|---|---|
| `Run` (application entry point) | Implemented |
| `models` package — `User`, `Member`, `Trainer`, `Admin`, `MembershipPlan`, `PaymentProcess`, `Payment`, `PaymentDecorator`, `ReceiptAuditDecorator`, `Session`, `Attendance` | Implemented |
| `services.GymSystemManager` (Singleton + Facade data registry) | Implemented |
| `services.FileStorageService` (CSV persistence — `data/*.csv`) | Implemented |
| `exceptions` package — `DuplicateUserException`, `InvalidLoginException`, `InvalidPaymentException`, `SessionFullException` | Implemented |
| `ui.LoginForm`, `ui.RegisterForm` | Implemented |
| `ui.MemberDashboard`, `ui.TrainerDashboard`, `ui.AdminDashboard` | Implemented |
| `ui.UITheme` + `ui.DarkDialog` (shared dark theme & styled dialogs) | Implemented |

---

## Table of Contents

1. [The Four Pillars of OOP](#1-the-four-pillars-of-oop)
2. [Core System Classes & Relationships](#2-core-system-classes--relationships)
3. [Additional Technical Implementation](#3-additional-technical-implementation)
   - [Design Patterns — Singleton, Facade, and Decorator](#34-design-patterns---singleton-facade-and-decorator)
4. [How to Run](#4-how-to-run)
5. [Demo Login Credentials](#5-demo-login-credentials)
6. [Project Structure](#6-project-structure)

---

## 1. The Four Pillars of OOP

### 1.1 Abstraction (Abstract Classes & Interfaces)

Abstraction hides implementation detail and exposes only the behavior each part of the system needs to know about.

| Where | Evidence in code |
|---|---|
| `models.User` | Declared as `public abstract class User`. It defines the shared identity of every account (`userID`, `name`, `email`, `password`, `role`) plus the contract `public abstract String getDashBoardTitle();` — every subclass **must** supply its own dashboard title. |
| `models.PaymentProcess` | `public interface PaymentProcess { void processPayment() throws Exception; }`. `models.Payment` and `models.PaymentDecorator` implement `PaymentProcess`, so the rest of the system can trigger `processPayment()` on any payment object (or wrapped decorator) without knowing how settlement or auditing is performed. |

**Effect:** `MemberDashboard`, `TrainerDashboard`, and `AdminDashboard` call `user.getDashBoardTitle()` without knowing which concrete subclass they received, and `GymSystemManager` calls `decoratedPayment.processPayment()` through the `PaymentProcess` interface reference.

---

### 1.2 Inheritance

`models.Member`, `models.Trainer`, and `models.Admin` all **extend** the abstract `models.User`.

```
                User  (abstract)
                  ^
      ┌───────────┼───────────┐
   Member      Trainer      Admin
```

Each subclass calls `super(userId, name, email, password, "<Role>")` in its constructor, so field validation and the login/logout behavior are written **once** in `User` and reused by all three roles:

| Subclass | Extra fields | Role passed to `super()` |
|---|---|---|
| `Member` | `membershipNumber`, `membershipPlan`, `joinDate`, `expiryDate`, `status`, `bookedSessions` | `"Member"` |
| `Trainer` | `trainerID`, `specialization`, `schedule` | `"Trainer"` |
| `Admin` | `adminID` | `"Admin"` |

In addition, `models.ReceiptAuditDecorator` extends the abstract `models.PaymentDecorator`, and all four custom exceptions extend `Exception`. `models.Attendance` and `models.Payment` also use composition (`Attendance` holds a `Member` and a `Session`; `Payment` holds a `Member` and a `MembershipPlan`), which keeps the model layer reusable and free of duplicated fields.

---

### 1.3 Encapsulation

All fields in every model class are **`private`**, and every write goes through a **setter that validates** before assigning:

| Class | Private fields | Validated setter(s) |
|---|---|---|
| `User` | `userID`, `name`, `email`, `password`, `role` | `setUserID()` enforces the `XX-XXXX-XXX` format via `matches("\\d{2}-\\d{4}-\\d{3}")`; `setName()` rejects empty names; `setEmail()` requires `@`; `setPassword()` requires at least 4 characters. |
| `MembershipPlan` | `planID`, `planName`, `price`, `durationMonths`, `description` | `setPrice()` throws if the price is negative; `setDurationMonths()` throws if the duration is 0 or below. |
| `Payment` | `paymentID`, `member`, `plan`, `amount`, `paymentDate`, `method`, `status` | `setAmount()` throws if the amount is `<= 0`. |
| `Member` | `membershipNumber`, `membershipPlan`, `joinDate`, `expiryDate`, `status`, `bookedSessions` | `renewPlan()` recalculates `expiryDate` from the later of today or the current expiry and reactivates the membership (`GymSystemManager.bookSession()` enforces active status). |
| `Session` | `sessionID`, `trainer`, `enrolledMembers`, `sessionDate`, `type`, `maxCapacity`, `status` | `book()` throws `SessionFullException` if the session is `"Cancelled"` or already at `maxCapacity`. |
| `Attendance` | `attendanceID`, `member`, `session`, `checkInTime`, `present` | `setPresent()` / `setCheckInTime()` are the only mutators; the timestamp is captured internally at construction. |

Because the fields are private, an object can never be placed in an invalid state from the outside, e.g. `new MembershipPlan(1, "Gold", -500, 0, "...")` fails immediately instead of corrupting the plan list.

---

### 1.4 Polymorphism

Polymorphism is demonstrated through **method overriding** on `getDashBoardTitle()`, `processPayment()`, and `toString()` (plus **method overloading** on `GymSystemManager.processPayment(...)`):

```java
// User.java (abstract contract)
public abstract String getDashBoardTitle();

// Member.java
@Override
public String getDashBoardTitle() { return "Member Portal - " + getName(); }

// Trainer.java
@Override
public String getDashBoardTitle() { return "Trainer Portal - " + getName() + " (" + specialization + ")"; }

// Admin.java
@Override
public String getDashBoardTitle() { return "Admin Control Panel - " + getName(); }
```

Calling `user.getDashBoardTitle()` on a `User` reference executes the **subclass's** version at runtime, so a single line in a dashboard window personalizes itself for whoever logged in:

- `Member.toString()` → `Juan Dela Cruz (#1001 - Active)`
- `User.toString()` → `[Member] Juan Dela Cruz (member@gym.com )`
- `MembershipPlan.toString()` → `Gold (₱1500.00 / 1 mo)`
- `Session.toString()` → `Strength (3/10) - 2026-11-20T08:00`
- `Attendance.toString()` → `Juan Dela Cruz | Strength | Present | 2026-11-20T08:12`

`LoginForm` routes by runtime type (`instanceof` pattern matching):

```java
if (matchedUser instanceof Member member) {
    UITheme.switchFrame(this, new MemberDashboard(member));
} else if (matchedUser instanceof Trainer trainer) {
    UITheme.switchFrame(this, new TrainerDashboard(trainer));
} else if (matchedUser instanceof Admin admin) {
    UITheme.switchFrame(this, new AdminDashboard(admin));
}
```

The manager's query methods use the same polymorphic filtering over `List<User>`:

```java
for (User u : users) {
    if (u instanceof Member m) result.add(m);
}
```

---

## 2. Core System Classes & Relationships

### 2.1 Class Diagram

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String userID
        -String name
        -String email
        -String password
        -String role
        +User(userID, name, email, password, role)
        +setUserID(String) void
        +setName(String) void
        +setEmail(String) void
        +setPassword(String) void
        +login(String, String) boolean
        +logout() void
        +getDashBoardTitle()* String
        +toString() String
    }

    class Member {
        -int membershipNumber
        -MembershipPlan membershipPlan
        -LocalDate joinDate
        -LocalDate expiryDate
        -String status
        -List~Session~ bookedSessions
        +renewPlan(MembershipPlan) void
        +getDashBoardTitle() String
        +toString() String
    }

    class Trainer {
        -int trainerID
        -String specialization
        -String schedule
        +getDashBoardTitle() String
    }

    class Admin {
        -int adminID
        +getDashBoardTitle() String
    }

    class MembershipPlan {
        -int planID
        -String planName
        -double price
        -int durationMonths
        -String description
        +setPrice(double) void
        +setDurationMonths(int) void
        +toString() String
    }

    class PaymentProcess {
        <<interface>>
        +processPayment() void
    }

    class Payment {
        -int paymentID
        -Member member
        -MembershipPlan plan
        -double amount
        -LocalDate paymentDate
        -String method
        -String status
        +setAmount(double) void
        +processPayment() void
        +toString() String
    }

    class PaymentDecorator {
        <<abstract>>
        #PaymentProcess wrappedPayment
        +processPayment() void
    }

    class ReceiptAuditDecorator {
        +processPayment() void
    }

    class Session {
        -int sessionID
        -Trainer trainer
        -List~Member~ enrolledMembers
        -LocalDateTime sessionDate
        -String type
        -int maxCapacity
        -String status
        +book(Member) void
        +cancel(Member) void
        +cancelSession() void
        +toString() String
    }

    class Attendance {
        -int attendanceID
        -Member member
        -Session session
        -LocalDateTime checkInTime
        -boolean present
        +setPresent(boolean) void
        +setCheckInTime(LocalDateTime) void
        +toString() String
    }

    class GymSystemManager {
        -GymSystemManager instance$
        -List~User~ users
        -List~MembershipPlan~ plans
        -List~Session~ sessions
        -List~Payment~ payments
        -List~Attendance~ attendanceRecords
        +getInstance()$ GymSystemManager
        +registerMember(String, String, String) Member
        +authenticate(String, String) User
        +generateUserID() String
        +bookSession(Member, int) void
        +cancelBooking(Member, int) void
        +processPayment(Member, MembershipPlan, String) Payment
        +markAttendance(Member, Session, boolean) void
        +addMember(...) Member
        +removeMember(String) void
        +toggleMemberStatus(String) void
        +addTrainer(...) Trainer
        +removeTrainer(String) void
        +updateTrainerSchedule(String, String) void
        +createSession(Trainer, LocalDateTime, String, int) Session
        +addPlan(...) MembershipPlan
        +updatePlanPrice(int, double) void
        +deletePlan(int) void
        +getTotalCompletedRevenue() double
    }

    class FileStorageService {
        <<utility>>
        -File DATA_DIR$
        +savePlans(List~MembershipPlan~)$ void
        +loadPlans()$ List~MembershipPlan~
        +saveUsers(List~User~)$ void
        +loadUsers(List~MembershipPlan~)$ List~User~
        +saveSessions(...)$ void
        +savePayments(...)$ void
        +saveAttendance(...)$ void
    }

    class DuplicateUserException {
        <<checked>>
    }

    class InvalidLoginException {
        <<checked>>
    }

    class InvalidPaymentException {
        <<checked>>
    }

    class SessionFullException {
        <<checked>>
    }

    %% Inheritance
    User <|-- Member
    User <|-- Trainer
    User <|-- Admin

    %% Payment implementation and decorators
    PaymentProcess <|.. Payment
    PaymentProcess <|.. PaymentDecorator
    PaymentDecorator <|-- ReceiptAuditDecorator
    PaymentDecorator o--> PaymentProcess : wraps

    %% Member and membership plan
    Member "0..*" --> "1" MembershipPlan : subscribes to

    %% Payment associations
    Payment "*" --> "1" Member : paid by
    Payment "*" --> "1" MembershipPlan : for

    %% Session associations
    Session "*" --> "1" Trainer : handled by
    Session "0..*" --> "0..*" Member : enrolls
    Member "1" --> "0..*" Session : books

    %% Attendance associations
    Attendance "*" --> "1" Member : records
    Attendance "*" --> "1" Session : for

    %% Manager aggregation
    GymSystemManager "1" o-- "0..*" User : manages
    GymSystemManager "1" o-- "0..*" MembershipPlan : manages
    GymSystemManager "1" o-- "0..*" Session : manages
    GymSystemManager "1" o-- "0..*" Payment : manages
    GymSystemManager "1" o-- "0..*" Attendance : manages

    %% Persistence dependency
    GymSystemManager ..> FileStorageService : persists via

    %% Exception dependencies
    GymSystemManager ..> DuplicateUserException : throws
    GymSystemManager ..> InvalidLoginException : throws
    GymSystemManager ..> InvalidPaymentException : throws
    GymSystemManager ..> SessionFullException : throws
```

### 2.2 Relationship Summary

| Relationship | Type | Classes | Why |
|---|---|---|---|
| Generalization | Inheritance | `User` → `Member`, `Trainer`, `Admin` | All accounts share identity, login and dashboard contract. |
| Realization | Interface implementation | `PaymentProcess` → `Payment` | Payment behavior is abstracted; `Payment` supplies `processPayment()`. |
| Association | One-to-one | `Member` → `MembershipPlan` | A member currently holds exactly one active plan. |
| Association | One-to-many | `Session` → `Member` (`enrolledMembers`) | A session holds the list of enrolled members, capped by `maxCapacity`. |
| Association | One-to-many | `Member` → `Session` (`bookedSessions`) | A member keeps their own list of booked sessions. |
| Association | One-to-many | `Trainer` → `Session` | Each session is handled by one trainer. |
| Association | Many-to-many (resolved) | `Member` ↔ `Session` | Linked through both lists plus `Attendance`. |
| Association | One-to-many | `Member`/`Session` → `Attendance` | Attendance is the join record with a `checkInTime` and `present` flag. |
| Aggregation / Registry | Singleton manager | `GymSystemManager` → all models | One central object owns the in-memory collections and persists them to CSV. |
| Dependency | Persistence | `GymSystemManager` → `FileStorageService` | The manager delegates every read/write of data/*.csv to the static utility class. |


## 3. Additional Technical Implementation

### 3.1 Exception Handling

The system relies on **three complementary layers** of exception handling:

**1) Custom checked exceptions (`exceptions` package).** Business-rule failures that a caller must acknowledge:

```java
public class DuplicateUserException extends Exception { ... } // duplicate email / user ID
public class InvalidLoginException extends Exception { ... }  // wrong credentials
public class InvalidPaymentException extends Exception { ... } // non-positive or insufficient payment
public class SessionFullException extends Exception { ... }    // cancelled or full session
```

`GymSystemManager.authenticate()` throws `InvalidLoginException` when no account matches; `registerMember()` / `addMember()` / `addTrainer()` throw `DuplicateUserException` when the email or user ID already exists; `Session.book()` throws `SessionFullException`; and `Payment.processPayment()` / `GymSystemManager.processPayment()` throw `InvalidPaymentException`.

**2) Custom validation using built-in unchecked exceptions.** Every setter guards its own invariants:

```java
// User.java
public void setUserID(String userID) {
    if (userID == null || !userID.trim().matches("\\d{2}-\\d{4}-\\d{3}")) {
        throw new IllegalArgumentException("User ID must follow the format XX-XXXX-XXX (e.g., 25-1824-135).");
    }
    this.userID = userID.trim();
}

// Session.java - capacity & cancellation rule
public void book(Member member) throws SessionFullException {
    if ("Cancelled".equalsIgnoreCase(status)) throw new SessionFullException("Cannot book a cancelled session.");
    if (enrolledMembers.size() >= maxCapacity) throw new SessionFullException("Session is already full.");
    ...
}

// Payment.java - settlement rule (implements PaymentProcess)
@Override
public void processPayment() throws InvalidPaymentException {
    if (plan != null && amount < plan.getPrice()) {
        this.status = "Failed";
        throw new InvalidPaymentException(
                "Insufficient payment for " + plan.getPlanName()
                        + " (Required: PHP " + String.format("%.2f", plan.getPrice())
                        + ", Paid: PHP " + String.format("%.2f", amount) + ")."
        );
    }
    this.status = "Completed";
    if (member != null && plan != null) {
        member.renewPlan(plan);   // activates / extends membership
    }
}
```

**3) GUI-level catching and user feedback.** Actions are wrapped in `try-catch`, and errors are shown back to the user via inline labels or the shared `UITheme` dialog helpers (styled by `DarkDialog`) instead of crashing the window:

```java
// LoginForm.java
try {
    User matchedUser = manager.authenticate(userID, password);
    // ... route to the matching dashboard
} catch (InvalidLoginException ex) {
    if (PasswordinvalidLabel != null) {
        PasswordinvalidLabel.setText(ex.getMessage());
    }
    passwordField1.setText("");
}

// RegisterForm.java
try {
    Member newMember = manager.registerMember(name, email, password);
    ...
} catch (DuplicateUserException | IllegalArgumentException ex) {
    UITheme.showMessageDialog(this, ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
}
```

`LoginForm` also validates input format before the exception layer is reached:

```java
if (!userID.matches("\\d{2}-\\d{4}-\\d{3}")) {
    textField1.setText("");
    PasswordinvalidLabel.setText("Invalid User ID format. (XX-XXXX-XXX).");
    return;
}
```

### 3.2 File Handling (CSV Persistence)

All records are persisted as plain **CSV text files** inside the `data/` folder, written and read by `services.FileStorageService` using `BufferedReader` / `BufferedWriter` (`java.io` + `java.nio`). No external database is required, so the project runs offline on any machine with a JDK. The `data/` directory is created automatically (`DATA_DIR.mkdirs()` in a static initializer). Completed payments are also appended to `data/receipts.txt` by `ReceiptAuditDecorator`.

```
data/
├── users.csv
├── plans.csv
├── sessions.csv
├── payments.csv
├── attendance.csv
└── receipts.txt        (appended by ReceiptAuditDecorator on completed payments)
```

**CSV structure:**

| File | Header (row 1) | Sample row |
|---|---|---|
| `users.csv` | `role,userID,name,email,password,extra1,extra2,extra3` | `Member,25-1001-100,Juan Dela Cruz,juan@gym.com,pass1234,1001,1,2026-11-22\|2028-04-22\|Active` |
| `plans.csv` | `planID,planName,price,durationMonths,description` | `1,Monthly Basic,1200.0,1,Gym floor access` |
| `sessions.csv` | `sessionID,trainerUserID,sessionDate,type,maxCapacity,status,enrolledMemberIDs` | `101,25-1231-123,2026-11-23T09:00,Strength & Conditioning,15,Scheduled,26-1233-830` |
| `payments.csv` | `paymentID,memberUserID,planID,amount,paymentDate,method,status` | `501,25-1001-100,1,1200.0,2026-11-22,GCash,Completed` |
| `attendance.csv` | `attendanceID,memberUserID,sessionID,checkInTime,present` | `1,25-1001-100,101,2026-11-27T09:53:10,false` |

**Design notes**

- A **single** `users.csv` stores all three roles. The `role` column drives reconstruction, and the `extra1`–`extra3` columns carry role-specific data: `Admin` → `adminID`; `Trainer` → `trainerID`, specialization, schedule; `Member` → `membershipNumber`, `planID`, and a `join|expiry|status` triple. This avoids three parallel files that could drift out of sync.
- Dates use `LocalDate.toString()` (`yyyy-MM-dd`); timestamps use `LocalDateTime.toString()` (`yyyy-MM-ddTHH:mm`), so both parse back with `LocalDate.parse()` / `LocalDateTime.parse()`.
- Multi-value cells (`enrolledMemberIDs`, the member date triple) are joined with `;` or `|` to stay inside one CSV field.
- On startup the manager's `loadAllData()` reads the files into the in-memory lists, then `syncCounters()` scans every loaded record so generated IDs (membership numbers, session/payment/attendance IDs, user-ID sequence) never collide with persisted data. If both `plans.csv` and `users.csv` are empty, `seedDefaultData()` populates the default data and saves it.
- Reading is defensive: a missing file is treated as an empty list and malformed rows are skipped with a console warning (`warnSkipped`) instead of stopping the program.
- Every mutation (register, book, cancel, pay, mark attendance, add/remove members, trainers, plans) immediately rewrites the affected CSV, so no change is ever lost on close.

### 3.3 GUI Screens

The GUI is built with **Java Swing**, designed in the IntelliJ GUI Designer (`.form` files) and themed at runtime by `ui.UITheme` (dark navy surfaces, gradient buttons, glass cards, hero header, styled tables/tabs/combo boxes). `ui.DarkDialog` provides drop-in replacements for `JOptionPane` message/confirm/input dialogs in the same dark-athletic style.

| Screen | Class | Purpose |
|---|---|---|
| **Login** | `ui.LoginForm` | `JTextField` for User ID (auto-formatted `XX-XXXX-XXX`), `JPasswordField` for password, `Log In` and `Create New Account` buttons. Validates the `XX-XXXX-XXX` format, authenticates through `GymSystemManager.authenticate()`, clears the password on failure, then opens the matching dashboard (Member/Trainer/Admin). |
| **Register** | `ui.RegisterForm` | Self-service Member sign-up (Full Name, Email, Password, Confirm Password). Validates name length, email format/domain, password length and match, then calls `manager.registerMember()` which auto-generates a User ID in the `YY-SSSS-RRR` format. The generated ID is shown in a confirmation dialog for the member to save. |
| **Member Dashboard** | `ui.MemberDashboard` | `member.getDashBoardTitle()` header plus stat cards for Current Plan, Expiry Date, and Status. Tabs: Book Session (table of sessions with Book / Cancel buttons), Renew Plan (plan combo box, payment method, price card, "Process Payment / Renew" button), Attendance (personal attendance table), and Logout. |
| **Trainer Dashboard** | `ui.TrainerDashboard` | `trainer.getDashBoardTitle()` header with trainer ID, specialization, and schedule. Sessions table filtered by a session combo box; buttons to Update Schedule (`yyyy-MM-dd HH:mm`), Cancel Session, and Mark Present / Mark Absent for the selected enrolled member (saved to `attendance.csv`). |
| **Admin Dashboard** | `ui.AdminDashboard` | `admin.getDashBoardTitle()` header with live stat pills (member / trainer counts, total completed revenue). Tabs: Manage Members (Add, Remove, Toggle Active/Inactive), Manage Trainers (Add, Remove, Edit Schedule, Create Session), Membership Plans (Add, Edit Price, Delete), Payments & Reports (payments table, revenue summary, Generate Summary Report). |

**Business flow behind the screens**

1. `RegisterForm` → `GymSystemManager.registerMember()` creates a `Member` with status `Inactive` and no plan and assigns a generated User ID.
2. Logging in with an `Inactive` account works, but booking a session is blocked by `GymSystemManager.bookSession()` until a plan is purchased.
3. `MemberDashboard` "Process Payment / Renew" → `GymSystemManager.processPayment()` creates a `Payment`, wraps it in `ReceiptAuditDecorator`, calls `decoratedPayment.processPayment()` (which verifies the amount covers the plan price and logs the receipt to `data/receipts.txt`), and on success `member.renewPlan()` sets the plan, extends `expiryDate` from the later of today or the current expiry, and flips the status to `Active`.
4. Booking → `Session.book()` enforces the capacity and cancelled-session rules; trainers then mark attendance; admins oversee everything and edit the catalog.

**Shared dialog helpers** keep the screens consistent: `UITheme.showMessageDialog(...)` for confirmations and caught errors, `UITheme.showConfirmDialog(...)` for Logout / Cancel Session / Remove Member / Remove Trainer / Delete Plan, and `UITheme.showInputDialog(...)` for quick inputs (new schedule date, member/trainer fields, plan price).

### 3.4 Design Patterns - Singleton, Facade, and Decorator

* **Singleton & Facade (`GymSystemManager`):** Ensures exactly one object owns the application data and acts as a single facade over `FileStorageService` and all `models.*` entities so UI screens never touch CSV files directly.
* **Decorator (`PaymentDecorator` & `ReceiptAuditDecorator`):** Wraps `PaymentProcess` (`Payment`) to append timestamped receipt records to `data/receipts.txt` whenever a payment succeeds, without modifying `Payment.java`.

```java
public class GymSystemManager {

    private static final GymSystemManager instance = new GymSystemManager();  // single shared instance

    private GymSystemManager() {          // private constructor
        loadAllData();                    // loads CSVs or seeds demo data
    }

    public static GymSystemManager getInstance() {   // global access point
        return instance;
    }
    // ... registerMember(), authenticate(), bookSession(), processPayment(), markAttendance(), ...
}
```

**Why it fits here:** the CSV files (`users.csv`, `payments.csv`, `attendance.csv`, …) must have exactly one writer. With a single instance, two dashboards can never hold divergent copies of the member list, and concurrent "save" calls from different screens cannot overwrite each other's changes. Wrapping `Payment` with `ReceiptAuditDecorator` keeps audit logging decoupled from core payment settlement logic.

---

## 4. How to Run

### Requirements

- **JDK 17 or higher** (`java -version` to check) — used for `instanceof` pattern matching.
- **IntelliJ IDEA** (recommended, because the UI screens use IntelliJ GUI Designer `.form` files).
- No database, no external libraries — pure Java SE (`Swing`, `java.time`, `java.io`).

### Option A - IntelliJ IDEA (Recommended)

1. `File → Open` and select the project folder.
2. Make sure the `src` folder is marked as **Sources Root** and the package layout is preserved (`models/`, `services/`, `exceptions/`, `ui/`).
3. Keep each `.form` file **beside** its `.java` class (e.g. `ui/LoginForm.form` next to `ui/LoginForm.java`) so IntelliJ's GUI Designer binds the form components during build.
4. Right-click **`src/Run.java`** → **Run 'Run.main()'** to start the full application at the Login screen. (`ui.AdminDashboard`, `ui.MemberDashboard`, and `ui.TrainerDashboard` each also have a `main()` for standalone preview.)

### Option B - Command line (after IntelliJ compiles the `.form` classes into `out/`)

```bash
# from the project root (after building with IntelliJ so GUI Designer forms are compiled into out/)
java -cp out/production/CapstonProject Run
```

> **Note:** Because the project uses IntelliJ GUI Designer `.form` files (bound at compile time by IntelliJ's form compiler), build the project once in IntelliJ IDEA before running from the command line. First run auto-creates the `data/` folder and seeds default data if the CSV files are absent or empty.

### First-run checklist

1. Launch `Run.main()` → the **Login** window appears.
2. Log in as **Admin** (`00-1111-222` / `admin123`) to verify member/trainer/plan tables, then generate a summary report.
3. Log out, log in as **Trainer** (`25-1231-123` / `trainer123`), and mark attendance for a session.
4. Register a **new member** through **Create New Account**, note the generated User ID, log in, buy a plan from **Renew Plan**, then book a session.
5. Close and relaunch to confirm the CSV files were written and reloaded correctly (IDs continue from where they left off).

---

## 5. Demo Login Credentials

### Bundled dataset (`data/users.csv` included in repository)

Ready to use immediately when launching the project as-is:

| Role | User ID | Password | Loaded record |
|---|---|---|---|
| **Admin** | `00-1111-222` | `admin123` | System Admin (adminID `101`), `admin@gym.com` |
| **Trainer** | `25-1231-123` | `trainer123` | Coach Alex — Strength & Conditioning, MWF 8AM-5PM (trainerID `201`) |
| **Trainer** | `25-1003-200` | `trainer123` | Coach Mia — Yoga & Pilates, TThS 9AM-6PM (trainerID `202`) |
| **Member** | `25-1001-100` | `pass1234` | Juan Dela Cruz, membership #1001, Monthly Basic, Active |
| **Member** | `25-1002-100` | `member123` | Maria Santos, membership #1002, Quarterly Pro, Active |

> **Fresh-seed fallback:** If `data/users.csv` and `data/plans.csv` are deleted or emptied, `GymSystemManager.seedDefaultData()` automatically creates: Admin `00-1111-222` / `admin123`, Trainer `25-1231-123` / `train123`, and Member `25-1234-567` / `mem123`.

**User ID format is enforced:** `XX-XXXX-XXX` (e.g. `00-1111-222`). Any other format is rejected on the login screen and by `User.setUserID()`. Passwords must be at least 4 characters in `User` (and at least 8 characters on self-service `RegisterForm`). Self-registered members receive an auto-generated ID (`YY-SSSS-RRR` — year, sequence, random digits) shown once at the end of registration.

---

## 6. Project Structure

```
CapstoneProject/
├── README.md
├── data/                                    (auto-created on first run)
│   ├── users.csv                            all roles in one file (role column)
│   ├── plans.csv
│   ├── sessions.csv
│   ├── payments.csv
│   ├── attendance.csv
│   └── receipts.txt                         payment audit trail (ReceiptAuditDecorator)
└── src/
    ├── Run.java                             (application entry point — launches LoginForm)
    ├── assets/                              (logos & background images)
    ├── models/
    │   ├── User.java                        (abstract — Abstraction, Encapsulation)
    │   ├── Member.java                      (Inheritance, Polymorphism)
    │   ├── Trainer.java                     (Inheritance, Polymorphism)
    │   ├── Admin.java                       (Inheritance, Polymorphism)
    │   ├── MembershipPlan.java              (Encapsulation — validated setters)
    │   ├── PaymentProcess.java              (interface — Abstraction)
    │   ├── Payment.java                     (implements PaymentProcess)
    │   ├── PaymentDecorator.java            (abstract Decorator on PaymentProcess)
    │   ├── ReceiptAuditDecorator.java       (logs completed receipts to data/receipts.txt)
    │   ├── Session.java                     (association: trainer + enrolled members)
    │   └── Attendance.java                  (join record: member + session)
    ├── services/
    │   ├── GymSystemManager.java            (Singleton & Facade: data registry + business actions)
    │   └── FileStorageService.java          (static CSV reader/writer for data/)
    ├── exceptions/
    │   ├── DuplicateUserException.java
    │   ├── InvalidLoginException.java
    │   ├── InvalidPaymentException.java
    │   └── SessionFullException.java
    └── ui/
        ├── LoginForm.java   + LoginForm.form      (entry screen)
        ├── RegisterForm.java + RegisterForm.form  (self-service sign-up)
        ├── MemberDashboard.java   + .form         (member portal)
        ├── TrainerDashboard.java  + .form         (trainer portal)
        ├── AdminDashboard.java    + .form         (admin control panel)
        ├── UITheme.java                           (shared dark theme engine)
        └── DarkDialog.java                        (styled modal dialogs)
```

---

<div align="center">

**CSIT227 - Object-Oriented Programming**
**Capstone Project | BSCS-2 (Group C)**
**Cebu Institute of Technology - University**

</div>
