# 🚆 Railway Ticket Booking Portal

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![OOP](https://img.shields.io/badge/Paradigm-OOP-blue?style=for-the-badge)
![Console App](https://img.shields.io/badge/Interface-Console-lightgrey?style=for-the-badge)

A modular, console-based **Railway Ticket Booking Portal** developed in Java. Designed as a B.Tech Object-Oriented Programming (OOP) project, this application simulates real-world railway reservation workflows with role-based access, dynamic fare calculation, and persistent file storage.

---

## ✨ Key Features

### 👤 Passenger Portal
* **Browse & Search Trains:** View all scheduled trains or filter trains by source and destination stations.
* **Ticket Booking:** Book seats across multiple coach classes (**SL**, **3AC**, **1AC**) with automatic fare multipliers (`1.0x`, `1.5x`, `2.5x`).
* **PNR Generation & Status:** Generates a unique PNR upon booking and allows passengers to look up ticket details anytime.
* **Ticket Cancellation:** Cancels active bookings by PNR and automatically restores available seat counts.

### 🛠️ Admin Portal
* **Secure Access:** Password-protected login (`admin123`).
* **Train Management:** Add new trains with custom routes, seat capacities, and base fares.
* **Booking Oversight:** View all active passenger bookings across the system.

### 💾 Data Persistence
* Automatically saves and loads train schedules (`trains.txt`) and passenger tickets (`tickets.txt`) using Java File I/O.

---

## 🧠 OOP Concepts Implemented

| Concept | Implementation in Project |
| :--- | :--- |
| **Packages** | Organized cleanly into `model`, `service`, `exception`, and default entry package (`Main.java`). |
| **Abstraction** | `User` abstract class defining common attributes and abstract `showMenu()` behavior; `Bookable` interface defining ticket operations. |
| **Inheritance** | `Admin` and `Passenger` extend the `User` base class. |
| **Polymorphism** | Dynamic method dispatch via `User` references overriding `showMenu()` for role-specific menus. |
| **Encapsulation** | Private fields with controlled getters and setters inside `Train` and `Ticket` models. |
| **Exception Handling** | Custom checked exceptions (`NoSeatsException`, `InvalidPNRException`) and input validation (`InputMismatchException`). |
| **File Handling & Arrays** | Fixed-size object arrays (`Train[]`, `Ticket[]`) synchronized with `.txt` files via `BufferedReader` and `BufferedWriter`. |

---

## 📂 Project Structure

```text
Railway-Ticket-Booking-Portal/
├── src/
│   ├── exception/
│   │   ├── InvalidPNRException.java
│   │   └── NoSeatsException.java
│   ├── model/
│   │   ├── Admin.java
│   │   ├── Passenger.java
│   │   ├── Ticket.java
│   │   ├── Train.java
│   │   └── User.java
│   ├── service/
│   │   ├── Bookable.java
│   │   ├── FileService.java
│   │   └── RailwayService.java
│   └── Main.java
├── .gitignore
└── README.md
