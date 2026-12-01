import java.io.*;
import java.util.InputMismatchException;
import java.util.Scanner;

// ==========================================
// 1. CUSTOM EXCEPTIONS
// ==========================================
class NoSeatsException extends Exception {
    public NoSeatsException(String message) {
        super(message);
    }
}

class InvalidPNRException extends Exception {
    public InvalidPNRException(String message) {
        super(message);
    }
}

// ==========================================
// 2. INTERFACE
// ==========================================
interface Bookable {
    void bookTicket(String trainNumber, String passengerName, int age, String coachClass)
            throws NoSeatsException, InvalidPNRException;
    void cancelTicket(String pnr) throws InvalidPNRException;
}

// ==========================================
// 3. MODEL CLASSES (Abstraction, Inheritance, Polymorphism, Encapsulation)
// ==========================================
abstract class User {
    protected String username;

    public User(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public abstract void showMenu(Scanner scanner, RailwayService service);
}

class Admin extends User {
    public Admin(String username) {
        super(username);
    }

    @Override
    public void showMenu(Scanner scanner, RailwayService service) {
        int choice = 0;
        do {
            System.out.println("\n=== ADMIN PORTAL (" + username + ") ===");
            System.out.println("1. Add New Train");
            System.out.println("2. View All Trains");
            System.out.println("3. View All Bookings");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");

            try {
                choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Train Number: ");
                        String num = scanner.nextLine();
                        System.out.print("Enter Train Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter Source Station: ");
                        String src = scanner.nextLine();
                        System.out.print("Enter Destination Station: ");
                        String dest = scanner.nextLine();
                        System.out.print("Enter Total Seats: ");
                        int seats = scanner.nextInt();
                        System.out.print("Enter Base Fare (Rs): ");
                        double fare = scanner.nextDouble();
                        scanner.nextLine();

                        service.addTrain(new Train(num, name, src, dest, seats, fare));
                        break;
                    case 2:
                        service.displayAllTrains();
                        break;
                    case 3:
                        service.displayAllTickets();
                        break;
                    case 4:
                        System.out.println("Logging out from Admin Portal...");
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a valid number.");
                scanner.nextLine();
            }
        } while (choice != 4);
    }
}

class Passenger extends User {
    public Passenger(String username) {
        super(username);
    }

    @Override
    public void showMenu(Scanner scanner, RailwayService service) {
        int choice = 0;
        do {
            System.out.println("\n=== PASSENGER PORTAL (" + username + ") ===");
            System.out.println("1. View All Available Trains");
            System.out.println("2. Search Trains by Route");
            System.out.println("3. Book a Ticket");
            System.out.println("4. Check Ticket Status (by PNR)");
            System.out.println("5. Cancel Ticket");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            try {
                choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        service.displayAllTrains();
                        break;
                    case 2:
                        System.out.print("Enter Source Station: ");
                        String src = scanner.nextLine();
                        System.out.print("Enter Destination Station: ");
                        String dest = scanner.nextLine();
                        service.searchTrains(src, dest);
                        break;
                    case 3:
                        System.out.print("Enter Train Number to Book: ");
                        String trainNum = scanner.nextLine();
                        System.out.print("Enter Passenger Name: ");
                        String pName = scanner.nextLine();
                        System.out.print("Enter Age: ");
                        int age = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Select Coach Class (SL / 3AC / 1AC): ");
                        String coach = scanner.nextLine().toUpperCase();

                        service.bookTicket(trainNum, pName, age, coach);
                        break;
                    case 4:
                        System.out.print("Enter PNR Number: ");
                        String pnrSearch = scanner.nextLine();
                        service.viewTicketByPNR(pnrSearch);
                        break;
                    case 5:
                        System.out.print("Enter PNR Number to Cancel: ");
                        String pnrCancel = scanner.nextLine();
                        service.cancelTicket(pnrCancel);
                        break;
                    case 6:
                        System.out.println("Logging out from Passenger Portal...");
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (NoSeatsException | InvalidPNRException e) {
                System.out.println("Booking Error: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter numbers where required.");
                scanner.nextLine();
            }
        } while (choice != 6);
    }
}

class Train {
    private String trainNumber;
    private String trainName;
    private String source;
    private String destination;
    private int availableSeats;
    private double baseFare;

    public Train(String trainNumber, String trainName, String source, String destination, int availableSeats, double baseFare) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.availableSeats = availableSeats;
        this.baseFare = baseFare;
    }

    public String getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public int getAvailableSeats() { return availableSeats; }
    public double getBaseFare() { return baseFare; }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public String toFileString() {
        return trainNumber + "," + trainName + "," + source + "," + destination + "," + availableSeats + "," + baseFare;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s -> %s | Seats: %d | Base Fare: Rs. %.2f",
                trainNumber, trainName, source, destination, availableSeats, baseFare);
    }
}

class Ticket {
    private String pnr;
    private String trainNumber;
    private String passengerName;
    private int passengerAge;
    private String coachClass;
    private double totalFare;

    public Ticket(String pnr, String trainNumber, String passengerName, int passengerAge, String coachClass, double totalFare) {
        this.pnr = pnr;
        this.trainNumber = trainNumber;
        this.passengerName = passengerName;
        this.passengerAge = passengerAge;
        this.coachClass = coachClass;
        this.totalFare = totalFare;
    }

    public String getPnr() { return pnr; }
    public String getTrainNumber() { return trainNumber; }
    public String getPassengerName() { return passengerName; }
    public int getPassengerAge() { return passengerAge; }
    public String getCoachClass() { return coachClass; }
    public double getTotalFare() { return totalFare; }

    public static double calculateFare(double baseFare, String coachClass) {
        switch (coachClass.toUpperCase()) {
            case "1AC":
                return baseFare * 2.5;
            case "3AC":
                return baseFare * 1.5;
            case "SL":
            default:
                return baseFare;
        }
    }

    public String toFileString() {
        return pnr + "," + trainNumber + "," + passengerName + "," + passengerAge + "," + coachClass + "," + totalFare;
    }

    @Override
    public String toString() {
        return String.format("PNR: %s | Train: %s | Passenger: %s (Age: %d) | Class: %s | Paid: Rs. %.2f",
                pnr, trainNumber, passengerName, passengerAge, coachClass, totalFare);
    }
}

// ==========================================
// 4. SERVICE CLASSES (File Handling & Core Logic)
// ==========================================
class FileService {
    private static final String TRAIN_FILE = "trains.txt";
    private static final String TICKET_FILE = "tickets.txt";

    public void saveTrains(Train[] trains, int count) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRAIN_FILE))) {
            for (int i = 0; i < count; i++) {
                writer.write(trains[i].toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving train data: " + e.getMessage());
        }
    }

    public int loadTrains(Train[] trains) {
        File file = new File(TRAIN_FILE);
        if (!file.exists()) {
            return 0;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && count < trains.length) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    trains[count++] = new Train(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3],
                            Integer.parseInt(parts[4]),
                            Double.parseDouble(parts[5])
                    );
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading train data: " + e.getMessage());
        }
        return count;
    }

    public void saveTickets(Ticket[] tickets, int count) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TICKET_FILE))) {
            for (int i = 0; i < count; i++) {
                writer.write(tickets[i].toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving ticket data: " + e.getMessage());
        }
    }

    public int loadTickets(Ticket[] tickets) {
        File file = new File(TICKET_FILE);
        if (!file.exists()) {
            return 0;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && count < tickets.length) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    tickets[count++] = new Ticket(
                            parts[0],
                            parts[1],
                            parts[2],
                            Integer.parseInt(parts[3]),
                            parts[4],
                            Double.parseDouble(parts[5])
                    );
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading ticket data: " + e.getMessage());
        }
        return count;
    }
}

class RailwayService implements Bookable {
    private Train[] trains;
    private int trainCount;

    private Ticket[] tickets;
    private int ticketCount;

    private FileService fileService;

    public RailwayService() {
        this.trains = new Train[50];
        this.tickets = new Ticket[200];
        this.fileService = new FileService();

        this.trainCount = fileService.loadTrains(trains);
        this.ticketCount = fileService.loadTickets(tickets);

        if (this.trainCount == 0) {
            addTrain(new Train("12001", "Shatabdi Express", "New Delhi", "Bhopal", 40, 850.0));
            addTrain(new Train("12951", "Rajdhani Express", "Mumbai", "New Delhi", 30, 1450.0));
            addTrain(new Train("12627", "Karnataka Express", "Bengaluru", "New Delhi", 50, 1100.0));
        }
    }

    public void addTrain(Train train) {
        if (trainCount < trains.length) {
            trains[trainCount++] = train;
            fileService.saveTrains(trains, trainCount);
            System.out.println("Train added successfully: " + train.getTrainName());
        } else {
            System.out.println("Train database is full!");
        }
    }

    public void displayAllTrains() {
        System.out.println("\n--- AVAILABLE TRAINS ---");
        if (trainCount == 0) {
            System.out.println("No trains available.");
            return;
        }
        for (int i = 0; i < trainCount; i++) {
            System.out.println(trains[i]);
        }
    }

    public void searchTrains(String source, String destination) {
        System.out.println("\n--- SEARCH RESULTS ---");
        boolean found = false;
        for (int i = 0; i < trainCount; i++) {
            if (trains[i].getSource().equalsIgnoreCase(source.trim()) &&
                trains[i].getDestination().equalsIgnoreCase(destination.trim())) {
                System.out.println(trains[i]);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No trains found between " + source + " and " + destination);
        }
    }

    private Train findTrainByNumber(String trainNumber) {
        for (int i = 0; i < trainCount; i++) {
            if (trains[i].getTrainNumber().equalsIgnoreCase(trainNumber.trim())) {
                return trains[i];
            }
        }
        return null;
    }

    @Override
    public void bookTicket(String trainNumber, String passengerName, int age, String coachClass)
            throws NoSeatsException, InvalidPNRException {
        Train train = findTrainByNumber(trainNumber);
        if (train == null) {
            throw new InvalidPNRException("Train Number '" + trainNumber + "' does not exist.");
        }

        if (train.getAvailableSeats() <= 0) {
            throw new NoSeatsException("No seats available on " + train.getTrainName());
        }

        if (!coachClass.equals("SL") && !coachClass.equals("3AC") && !coachClass.equals("1AC")) {
            coachClass = "SL";
        }

        String pnr = "PNR" + (1000 + ticketCount + (int)(Math.random() * 900));
        double finalFare = Ticket.calculateFare(train.getBaseFare(), coachClass);

        train.setAvailableSeats(train.getAvailableSeats() - 1);
        Ticket newTicket = new Ticket(pnr, train.getTrainNumber(), passengerName, age, coachClass, finalFare);
        tickets[ticketCount++] = newTicket;

        fileService.saveTrains(trains, trainCount);
        fileService.saveTickets(tickets, ticketCount);

        System.out.println("\nTicket Booked Successfully!");
        System.out.println(newTicket);
    }

    public void viewTicketByPNR(String pnr) throws InvalidPNRException {
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getPnr().equalsIgnoreCase(pnr.trim())) {
                System.out.println("\n--- TICKET DETAILS ---");
                System.out.println(tickets[i]);
                return;
            }
        }
        throw new InvalidPNRException("No booking found with PNR: " + pnr);
    }

    @Override
    public void cancelTicket(String pnr) throws InvalidPNRException {
        int foundIndex = -1;
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getPnr().equalsIgnoreCase(pnr.trim())) {
                foundIndex = i;
                break;
            }
        }

        if (foundIndex == -1) {
            throw new InvalidPNRException("Cannot cancel. Invalid PNR: " + pnr);
        }

        Ticket cancelled = tickets[foundIndex];
        Train train = findTrainByNumber(cancelled.getTrainNumber());
        if (train != null) {
            train.setAvailableSeats(train.getAvailableSeats() + 1);
        }

        for (int i = foundIndex; i < ticketCount - 1; i++) {
            tickets[i] = tickets[i + 1];
        }
        tickets[--ticketCount] = null;

        fileService.saveTrains(trains, trainCount);
        fileService.saveTickets(tickets, ticketCount);

        System.out.println("Ticket with PNR " + pnr + " has been cancelled and seat restored.");
    }

    public void displayAllTickets() {
        System.out.println("\n--- ALL BOOKED TICKETS ---");
        if (ticketCount == 0) {
            System.out.println("No tickets booked yet.");
            return;
        }
        for (int i = 0; i < ticketCount; i++) {
            System.out.println(tickets[i]);
        }
    }
}

// ==========================================
// 5. MAIN ENTRY POINT
// ==========================================
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        RailwayService railwayService = new RailwayService();
        int roleChoice = 0;

        System.out.println("==========================================");
        System.out.println("   WELCOME TO RAILWAY TICKET PORTAL");
        System.out.println("==========================================");

        do {
            System.out.println("\nSelect Login Role:");
            System.out.println("1. Passenger");
            System.out.println("2. Admin");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            try {
                roleChoice = scanner.nextInt();
                scanner.nextLine();

                User currentUser = null;

                switch (roleChoice) {
                    case 1:
                        System.out.print("Enter your name: ");
                        String passengerName = scanner.nextLine();
                        currentUser = new Passenger(passengerName);
                        currentUser.showMenu(scanner, railwayService);
                        break;

                    case 2:
                        System.out.print("Enter Admin Password (default: admin123): ");
                        String pass = scanner.nextLine();
                        if (pass.equals("admin123")) {
                            currentUser = new Admin("SystemAdmin");
                            currentUser.showMenu(scanner, railwayService);
                        } else {
                            System.out.println("Incorrect password! Access denied.");
                        }
                        break;

                    case 3:
                        System.out.println("Thank you for using the Railway Ticket Portal. Goodbye!");
                        break;

                    default:
                        System.out.println("Invalid choice. Please select 1, 2, or 3.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number!");
                scanner.nextLine();
            }
        } while (roleChoice != 3);

        scanner.close();
    }
}