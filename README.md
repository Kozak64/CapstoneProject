
<div align="center">

# Hussle Fitness — Gym Membership System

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

---

## Table of Contents

1. The Four Pillars of OOP
2. Core System Classes & Relationships
3. Additional Technical Implementation
4. Design Patterns
5. Demo Login Credentials
6. Project Structure

---

## 1. The Four Pillars of OOP

### 1.1 Abstraction

Abstraction is applied in Hussle Fitness by defining common behaviors and requirements without exposing all the details of how those behaviors are carried out. The abstract `User` class provides shared information and behavior for the different account types, while requiring each account type to provide its own dashboard title. The `PaymentProcess` interface also defines a common payment operation. This allows the system to process different payment objects through the same general behavior without requiring the user interface to know the internal payment details.

### 1.2 Inheritance

Inheritance allows related classes to reuse common properties and behaviors. In the system, `Member`, `Trainer`, and `Admin` inherit from the abstract `User` class. They share account information and common user behavior while keeping their own role-specific information and functions. For example, members have membership details and booked sessions, trainers have specializations and schedules, and administrators have access to management functions. The payment audit decorator also extends the payment decorator class, while the custom exception classes inherit from Java's `Exception` class.

### 1.3 Encapsulation

Encapsulation is used by keeping the data fields of the model classes private and controlling access through methods. This protects important information and helps prevent invalid data from being stored in the system. Validation is performed when values are assigned or when certain actions are requested. For example, user information is checked before it is accepted, membership plan prices and durations must be valid, and payments must meet the required amount. Session booking also checks whether a session is cancelled or has reached its maximum capacity before allowing another member to enroll.

### 1.4 Polymorphism

Polymorphism allows the same method or reference to work with different object types while producing behavior appropriate to each type. In Hussle Fitness, the `Member`, `Trainer`, and `Admin` classes provide their own versions of the dashboard title method inherited from `User`. As a result, the system can work with a general user account and display the correct dashboard information based on the account that has logged in. The payment classes also use a shared payment operation, while individual model classes provide their own string representations for displaying information.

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

The system uses inheritance through the `User` class, which serves as the parent of `Member`, `Trainer`, and `Admin`. It also uses interface implementation through `PaymentProcess`, which is implemented by the payment-related classes.

Members can subscribe to membership plans and book training sessions handled by trainers. Sessions maintain a list of enrolled members, while attendance records connect members to their corresponding sessions.

The `GymSystemManager` manages the system's main data, including users, membership plans, sessions, payments, and attendance records. It also works with `FileStorageService` to save and retrieve information from CSV files.

---

## 3. Additional Technical Implementation

### 3.1 Exception Handling

The system uses custom exceptions to handle errors related to registration, login, payments, and session bookings. These include `DuplicateUserException`, `InvalidLoginException`, `InvalidPaymentException`, and `SessionFullException`.

Validation is also applied to important fields to prevent invalid information from being saved. The graphical interface catches these exceptions and displays appropriate error messages to users instead of allowing the application to crash.

### 3.2 File Handling (CSV Persistence)

The system uses CSV files to store user accounts, membership plans, training sessions, payments, and attendance records. The `FileStorageService` handles reading and writing data, while the `data` folder is automatically created when needed.

This allows the application to save information even after it is closed and reload the records when it starts again. Completed payment receipts are also recorded in a separate text file.

### 3.3 GUI Screens

The graphical interface is developed using Java Swing and IntelliJ IDEA GUI Designer. It uses a dark-themed design with shared components and styled dialogs to provide a consistent appearance throughout the application.

The system has three main dashboards. The Member Dashboard allows members to view their membership details, renew plans, book sessions, and check attendance. The Trainer Dashboard allows trainers to manage schedules, view sessions, and record attendance. The Admin Dashboard provides access to member and trainer management, membership plans, sessions, payments, and reports.

### 3.4 Design Patterns

The system implements three design patterns: Singleton, Facade, and Decorator.

The **Singleton Pattern** is implemented through `GymSystemManager`, which ensures that only one instance manages the application's main data. This keeps information consistent across different dashboards.

The **Facade Pattern** is also implemented through `GymSystemManager`, which provides a central interface for system operations. It simplifies communication between the graphical interface, models, and file storage service.

The **Decorator Pattern** is implemented through `PaymentDecorator` and `ReceiptAuditDecorator`. It adds receipt logging to the payment process without directly modifying the original payment class.

---

## 4. Demo Login Credentials

### Bundled Dataset (`data/users.csv` included in repository)

| Role | User ID | Password | Loaded record |
|---|---|---|---|
| **Admin** | `00-1111-222` | `admin123` | System Admin |
| **Trainer** | `25-1231-123` | `trainer123` | Coach Alex |
| **Trainer** | `25-1003-200` | `trainer123` | Coach Mia |
| **Member** | `25-1001-100` | `pass1234` | Juan Dela Cruz |
| **Member** | `25-1002-100` | `member123` | Maria Santos |

**Note:** If the data files are deleted or emptied, the system uses the default accounts defined in `GymSystemManager.seedDefaultData()`.

---

## 5. Project Structure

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
