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
| `models` package - `User`, `Member`, `Trainer`, `Admin`, `MembershipPlan`, `PaymentProcess`, `Payment`, `Session`, `Attendance` |  Implemented |
| `services.GymSystemManager` (Singleton data registry) |	Implemented |
| `services.FileStorageService` (CSV persistence — data/*.csv) | Implemented |
| exceptions package — `DuplicateUserException`, `InvalidLoginException`, `InvalidPaymentException`, `SessionFullException`	| Implemented |
| `ui.LoginForm`, `ui.RegisterForm`	| Implemented |
| `ui.MemberDashboard`, `ui.TrainerDashboard`, `ui.AdminDashboard` | Implemented |
| `ui.UITheme` + `ui.DarkDialog` (shared dark theme & styled dialogs) | Implemented |

---

## Table of Contents

1. [The Four Pillars of OOP]
2. [Core System Classes & Relationships]
3. [Additional Technical Implementation]
4. [Design Patterns]
5. [How to Run]
6. [Demo Login Credentials]
7. [Project Structure]

---

## 1. The Four Pillars of OOP

### 1.1 Abstraction (Abstract Classes & Interfaces)

Abstraction hides implementation detail and exposes only the behavior each part of the system needs to know about.

| Where | Evidence in code |
|---|---|
| `models.User` | Declared as public abstract class User. It defines the shared identity of every account (userID, name, email, password, role) plus the contract public abstract String `getDashBoardTitle()`; — every subclass **must** supply its own dashboard title. |
| `models.PaymentProcess` | `public interface PaymentProcess { void processPayment() throws Exception; }`. `models.Payment implements PaymentProcess`, so the rest of the system can trigger `processPayment()` on any payment object without knowing how the payment is settled (Cash, GCash, Credit/Debit Card). |

**Effect:** `MemberDashboard`, `TrainerDashboard`, and `AdminDashboard` call `user.getDashBoardTitle()` without knowing which concrete subclass they received, and the manager calls `payment.processPayment()` through the interface reference.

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

`models.Attendance` and `models.Payment` also use composition (`Attendance` holds a `Member` and a `Session`; `Payment` holds a `Member` and a `MembershipPlan`), which keeps the model layer reusable and free of duplicated fields.

---

### 1.3 Encapsulation

All fields in every model class are **`private`**, and every write goes through a **setter that validates** before assigning:

| Class | Private fields | Validated setter(s) |
|---|---|---|
| `User` | `userID`, `name`, `email`, `password`, `role` | `setUserID()` enforces the `XX-XXXX-XXX` format via `matches("\\d{2}-\\d{4}-\\d{3}")`; `setName()` rejects empty names; `setEmail()` requires `@`; `setPassword()` requires at least 4 characters. |
| `MembershipPlan` | `planID`, `planName`, `price`, `durationMonths`, `description` | `setPrice()` throws if the price is negative; `setDurationMonths()` throws if the duration is 0 or below. |
| `Payment` | `paymentID`, `member`, `plan`, `amount`, `paymentDate`, `method`, `status` | `setAmount()` throws if the amount is `<= 0`. |
| `Member` | `membershipNumber`, `membershipPlan`, `joinDate`, `expiryDate`, `status`, `bookedSessions` | `renewPlan()` recalculates `expiryDate` from the later of today or the current expiry and reactivates the membership (`GymSystemManager.bookSession()` enforces active status). |
| `Session` | `sessionID`, `trainer`, `enrolledMembers`, `sessionDate`, `type`, `maxCapacity`, `status` | `book()` throws if the session is `"Cancelled"` or already at `maxCapacity`. |
| `Attendance` | `attendanceID`, `member`, `session`, `checkInTime`, `present` | `setPresent()` / `setCheckInTime()` are the only mutators; the timestamp is captured internally at construction. |

Because the fields are private, an object can never be placed in an invalid state from the outside, e.g. `new MembershipPlan(1, "Gold", -500, 0, "...")` fails immediately instead of corrupting the plan list.

---

### 1.4 Polymorphism

Polymorphism is demonstrated through **method overriding** on `getDashBoardTitle()` and `toString()`:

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
- `User.toString()` → `[Member] Juan Dela Cruz (member@gym.com)`
- `MembershipPlan.toString()` → `Gold (₱1500.00 / 1 mo)`
- `Session.toString()` → `Strength (3/10) - 2026-11-20T08:00`
- `Attendance.toString()` → `Juan Dela Cruz | Strength | Present | 2026-11-20T08:12`

`LoginForm` also routes by runtime type (`instanceof`) once the dashboard screens are wired in:

```java
if (matchedUser instanceof Member member)        { new MemberDashboard(member).setVisible(true); }
else if (matchedUser instanceof Trainer trainer) { new TrainerDashboard(trainer).setVisible(true); }
else if (matchedUser instanceof Admin admin)     { new AdminDashboard(admin).setVisible(true); }
```

The manager's query methods use the same polymorphic filtering:

```java
for (User u : users) {
  if (i instanceof Member m)result.add(m);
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

    User <|-- Member
    User <|-- Trainer
    User <|-- Admin

    PaymentProcess <|.. Payment
    Member "1" --> "1" MembershipPlan : subscribes to
    Payment --> Member : paid by
    Payment --> MembershipPlan : for
    Session --> Trainer : handled by
    Session "1" --> "0..*" Member : enrolls
    Member "1" --> "0..*" Session : books
    Attendance --> Member : records
    Attendance --> Session : for

    GymSystemManager "1" o-- "0..*" User : manages
    GymSystemManager "1" o-- "0..*" MembershipPlan : manages
    GymSystemManager "1" o-- "0..*" Session : manages
    GymSystemManager "1" o-- "0..*" Payment : manages
    GymSystemManager "1" o-- "0..*" Attendance : manages
    GymSystemManager ..> FileStorageService : persists via
    GymSystemManager ..> DuplicateUserException : throws
    GymSystemManager ..> InvalidLoginException : throws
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

---

## 3. Additional Technical Implementation

### 3.1 Exception Handling

The system relies on **three complementary layers** of exception handling:

**1) Custom checked exceptions (exceptions package). Business-rule failures that a caller must acknowledge:

```java
public class DuplicateUserException extends Exception { ... } // duplicate email / user ID
public class InvalidLoginException extends Exception { ... } // wrong credentials 
public class InvalidPaymentException extends Exception { ... }
public class SessionFullException extends Exception { ... }

```
`GymSystemManager.authenticate()` throws `InvalidLoginException` when no account matches, and `registerMember()` / `addMember()` / `addTrainer()` throws `DuplicateUserException` when the email or user ID already exists.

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
public void processPayment() {
    if (plan != null && amount < plan.getPrice()) {
        this.status = "Failed";
        throw new IllegalArgumentException("Insufficient payment for plan: " + plan.getPlanName());
    }
    this.status = "Completed";
    if (member != null && plan != null) member.renewPlan(plan);   // activates / extends membership
}
```

**3) GUI-level catching and user feedback.** Actions are wrapped in `try-catch`, and the message is shown back to the user through the shared `UITheme` dialog helpers (styled by DarkDialog) instead of crashing the window:

```java
// LoginForm.java
try {
    User matchedUser = manager.authenticate(userID, password);
    // ... route to the matching dashboard
} catch (InvalidLoginException ex) {
    UITheme.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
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

`LoginForm` also validates input format before the exception layer is ever reached:

```java
if (!userID.matches("\\d{2}-\\d{4}-\\d{3}")) {
    UITheme.showMessageDialog(this, "Invalid User ID format. Use XX-XXXX-XXX.",
        "Invalid Format", JOptionPane.WARNING_MESSAGE);
    return;
}
```

### 3.2 File Handling (CSV Persistence)

All records are persisted as plain **CSV text files** inside the data/ folder, written and read by `services.FileStorageService` using BufferedReader / BufferedWriter (`java.io` + `java.nio`). No external database is required, so the project runs offline on any machine with a JDK. The data/ directory is created automatically (`DATA_DIR.mkdirs()` in a static initializer).

```
data/
├── users.csv
├── plans.csv
├── sessions.csv
├── payments.csv
└── attendance.csv
```

**CSV structure:**

| File | Header (row 1) | Sample row |
|---|---|---|
| `users.csv` | `	role,userID,name,email,password,extra1,extra2,extra3` | `Member,25-1001-100,Juan Dela Cruz,juan@gym.com,pass1234,1001,1,2026-11-22, 2026-12-22, Active` |
| `plans.csv` | `planID,planName,price,durationMonths,description` | `1,Monthly Basic,1200.0,1,Gym floor access` |
| `sessions.csv` | `sessionID,trainerID,type,sessionDate,maxCapacity,status,enrolledUserIDs` | `101,25-1231-123,2026-11-23T09:00,Strength & Conditioning,15,Scheduled,25-1001-100;26-1233-830` |
| `payments.csv` | `paymentID,userID,planID,amount,paymentDate,method,status` | `501,25-1001-100,1,1200.0,2026-11-22,GCash,Completed` |
| `attendance.csv` | `attendanceID,userID,sessionID,checkInTime,present` | `1,25-1001-100,101,2026-11-22T01:28:18,true` |

**Design notes**

- A **single** `users.csv` stores all three roles. The role column drives reconstruction, and the `extra1–extra3` columns carry role-specific data: `Admin` → `adminID`; `Trainer` → `trainerID`, specialization, schedule; `Member` → `membershipNumber`, `planID`, and a join|expiry|status triple. This avoids three parallel files that could drift out of sync.
- Dates use `LocalDate.toString()` (yyyy-MM-dd); timestamps use `LocalDateTime.toString()` (yyyy-MM-ddTHH:mm), so both parse back with `LocalDate.parse()` / `LocalDateTime.parse()`.
- Multi-value cells (`enrolledMemberIDs`, the member date triple) are joined with ; or | to stay inside one `CSV` field.
- On startup the manager's `loadAllData()` reads the files into the in-memory lists, then syncCounters() scans every loaded record so generated IDs (membership numbers, session/payment/attendance IDs, user-ID sequence) never collide with persisted data. If both plans.csv and `users.csv` are empty, seedDefaultData() populates the demo data below and saves it.
- Reading is defensive: a missing file is treated as an empty list and malformed rows are skipped with a console warning (warnSkipped) instead of stopping the program.
- Every mutation (register, book, cancel, pay, mark attendance, add/remove members, trainers, plans) immediately rewrites the affected CSV, so no change is ever lost on close.

### 3.3 GUI Screens

The GUI is built with **Java Swing**, designed in the IntelliJ GUI Designer (`.form` files) and themes at runtime by `ui.UITheme` (dark navy surfaces, gradeint buttons, glass cards, hero header, styled tables/tabs/combo boxes) `ui.DarkDialog` provide drop-in replacement for `JOptionPane` massege/comfirm/input dialogs in the same dark-athletic style.

| Screen | Class | Purpose |
|---|---|---|
| **Login** | `ui.LoginForm` | JTextField for User ID, JPasswordField for password, LOG IN → and CREATE NEW ACCOUNT buttons. Validates the XX-XXXX-XXX format, authenticates through GymSystemManager.authenticate(), clears the password on failure, then opens the matching dashboard (Member/Trainer/Admin). |
| **Register** | `ui.RegisterForm` | Self-service Member sign-up (Full Name, Email, Password, Confirm Password). Validates name length, email format, password length and match, then calls manager.registerMember() which auto-generates a User ID in the YY-SSSS-RRR format. The generated ID is shown in a confirmation dialog for the member to save. |
| **Member Dashboard** | `ui.MemberDashboard` | member.getDashBoardTitle() header plus stat cards for Current Plan, Expiry Date, and Status. Tabs: Book Session (table of sessions with Book / Cancel buttons), Renew Plan (plan combo box, payment method, price card, "Process Payment / Renew" button), Attendance (personal attendance table), and Logout. |
| **Trainer Dashboard** | `ui.TrainerDashboard` | trainer.getDashBoardTitle() header with trainer ID, specialization and schedule. Sessions table filtered by a session combo box; buttons to Update Schedule (yyyy-MM-dd HH:mm), Cancel Session, and Mark Present / Mark Absent for the selected enrolled member (saved to attendance.csv). |
| **Admin Dashboard** | `ui.AdminDashboard` | admin.getDashBoardTitle() header with live subtitle (member / trainer counts, total completed revenue). Tabs: Manage Members (Add, Remove, Toggle Active/Inactive), Manage Trainers (Add, Remove, Edit Schedule, Create Session), Membership Plans (Add, Edit Price, Delete), Payments & Reports (payments table, revenue summary, Generate Summary Report). |

**Business flow behind the screens**

1. RegisterForm → `GymSystemManager.registerMember()` creates a Member with status Inactive and no plan and assigns a generated User ID.
2. Logging in with an Inactive account works, but booking a session is blocked by `GymSystemManager.bookSession()` until a plan is purchased.
3. MemberDashboard "Process Payment / Renew" → `GymSystemManager.processPayment()` creates a Payment, calls `payment.processPayment()` (which verifies the amount covers the plan price), and on success `member.renewPlan()` sets the plan, extends expiryDate from the later of today or the current expiry, and flips the status to Active.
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

**Why it fits here:** the CSV files (`users.csv`, `payments.csv`, `attendance.csv`, …) must have exactly one writer. With a single instance, two dashboards can never hold divergent copies of the member list, and concurrent "save" calls from different screens cannot overwrite each other's changes.

---

## 4. How to Run

### Requirements

- **JDK 17 or higher** (`java -version` to check) - used for `instanceof` pattern matching.
- IntelliJ IDEA (recommended, for the GUI Designer `.form` files) or any IDE/terminal with `javac`.
- No database, no external libraries - pure Java SE (`Swing`, `java.time`, `java.io`).

### Option A - IntelliJ IDEA

1. File → Open and select the project folder.
2. Make sure the `src` folder is marked as **Sources Root** and the package layout is preserved (`models/`, `services/`, `exceptions/`, `ui/`).
3. Keep each .form file **beside** its .java class (e.g. `ui/LoginForm.form` next to `ui/LoginForm.java`) so the GUI Designer can regenerate the $$$setupUI$$$ code.
4. Run **ui.LoginForm** (via the editor gutter or a temporary run configuration) to start the full application. `ui.AdminDashboard`, `ui.MemberDashboard`, and `ui.TrainerDashboard` each also have a `main()` for standalone preview of a single screen.

### Option B - Command line

```bash
# from the project root
javac -d out $(find src -name "*.java")

# the dashboards expose main() entry points (open in preview mode)
java -cp out ui.AdminDashboard
java -cp out ui.TrainerDashboard
java -cp out ui.MemberDashboard
```

> **Note:** ui.LoginForm has no main() of its own — launch the full login flow from IntelliJ (Option A), or add a one-line main to LoginForm if CLI-first launch is needed. First run auto-creates the data/ folder and seeds demo data, so no manual setup is required.
### First-run checklist

1. Launch the app → the **Login** window appears.
2. Log in as **Admin** (00-1111-222 / admin123) to verify member/trainer/plan tables, then generate a summary report.
3.Log out, log in as **Trainer** (25-1231-123 / train123), and mark attendance for a session.
4. Register a **new member** through **CREATE NEW ACCOUNT**, note the generated User ID, log in, buy a plan from **Renew Plan**, then book a session.
5. Close and relaunch to confirm the CSV files were written and reloaded correctly (IDs continue from where they left off).

---

## 5. Demo Login Credentials

Seeded automatically by GymSystemManager.seedDefaultData() on the first run (and kept in data/users.csv), so the professor can test every screen immediately without registering:

| Role | User ID | Password | Loaded record |
|---|---|---|---|
| **Admin** | `25-1824-135` | `admin123` | System Admin (adminID 101), admin@gym.com |
| **Trainer** | `25-1231-123` | `train123` | Coach Alex — Strength & Conditioning, MWF 8AM-5PM (trainerID 201) |
| **Member** | `25-1231-124` | `mem123` | Juan Dela Cruz, membership #1001, Monthly Basic (₱1,200 / 1 month), Active |

**User ID format is enforced**: XX-XXXX-XXX (e.g. 25-1824-135). Any other format is rejected on the login screen and by `User.setUserID()`. Passwords must be at least 4 characters. Self-registered members receive an auto-generated ID (YY-SSSS-RRR — year, sequence, random digits) shown once at the end of registration.

---

## 6. Project Structure

```
GymMembershipSystem/
├── README.md
├── data/                              (auto-created on first run)
│   ├── users.csv                      all roles in one file (role column)
│   ├── plans.csv
│   ├── sessions.csv
│   ├── payments.csv
│   ├── attendance.csv
│   └── receipts.txt
└── src/
    ├── models/
    │   ├── User.java                  (abstract — Abstraction, Encapsulation)
    │   ├── Member.java                (Inheritance, Polymorphism)
    │   ├── Trainer.java               (Inheritance, Polymorphism)
    │   ├── Admin.java                 (Inheritance, Polymorphism)
    │   ├── MembershipPlan.java        (Encapsulation — validated setters)
    │   ├── PaymentProcess.java        (interface — Abstraction)
    │   ├── Payment.java               (implements PaymentProcess)
    │   ├── PaymentDecorator.java      (abstract Decorator on PaymentProcess)
    │   ├── ReceiptAuditDecorator.java (logs completed receipts to receipts.txt)
    │   ├── Session.java               (association: trainer + enrolled members)
    │   └── Attendance.java            (join record: member + session)
    ├── services/
    │   ├── GymSystemManager.java      (Singleton: data registry + business actions)
    │   └── FileStorageService.java    (static CSV reader/writer for data/)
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
        ├── UITheme.java                        (shared dark theme engine)
        └── DarkDialog.java                     (styled modal dialogs)
```

---

<div align="center">

**CSIT227 - Object-Oriented Programming**
**Capstone Project | BSCS-2 (Group C)**
**Cebu Institute of Technology - University**

</div>
