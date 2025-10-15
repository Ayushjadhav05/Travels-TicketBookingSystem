package travels;

import java.util.*;
import java.sql.*;

public class Main {

    public static void main(String[] args) {
        final String url = "jdbc:mysql://localhost:3306/shreeganeshtravels?createDatabaseIfNotExist=true";
        final String username = "root";
        final String pass = "Ayushj@8073";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found. Please add the MySQL connector jar to your project.");
            return;
        }

        try (Scanner sc = new Scanner(System.in);
             Connection con = DriverManager.getConnection(url, username, pass)) {

            System.out.println("Database connection successful.");

            try (Statement stmt = con.createStatement()) {
                String createCustomersTable = "CREATE TABLE IF NOT EXISTS Customers("
                        + "cusID INT AUTO_INCREMENT PRIMARY KEY,"
                        + "name VARCHAR(50) NOT NULL,"
                        + "email VARCHAR(50) UNIQUE,"
                        + "username VARCHAR(30) UNIQUE NOT NULL,"
                        + "password VARCHAR(30) NOT NULL,"
                        + "contact VARCHAR(15));";
                stmt.executeUpdate(createCustomersTable);

                String createDriversTable = "CREATE TABLE IF NOT EXISTS drivers("
                        + "d_ID INT AUTO_INCREMENT PRIMARY KEY,"
                        + "name VARCHAR(50) NOT NULL,"
                        + "license_no VARCHAR(20) UNIQUE NOT NULL,"
                        + "username VARCHAR(30) UNIQUE NOT NULL,"
                        + "password VARCHAR(30) NOT NULL,"
                        + "contact VARCHAR(15));";
                stmt.executeUpdate(createDriversTable);

                String createAdminTable = "CREATE TABLE IF NOT EXISTS admin("
                        + "a_Id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "username VARCHAR(30) UNIQUE NOT NULL,"
                        + "password VARCHAR(30) NOT NULL);";
                stmt.executeUpdate(createAdminTable);

                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM admin")) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        stmt.executeUpdate("INSERT INTO admin(username, password) VALUES('admin', 'admin123')");
                        System.out.println("Default admin user ('admin'/'admin123') created.");
                    }
                }

                String createRoutesTable = "CREATE TABLE IF NOT EXISTS routes("
                        + "r_id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "source VARCHAR(50) NOT NULL,"
                        + "destination VARCHAR(50) NOT NULL);";
                stmt.executeUpdate(createRoutesTable);

                String createBusesTable = "CREATE TABLE IF NOT EXISTS buses("
                        + "bus_id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "bus_number VARCHAR(20) UNIQUE NOT NULL,"
                        + "type VARCHAR(20),"
                        + "capacity INT NOT NULL);";
                stmt.executeUpdate(createBusesTable);

                String createBookingsTable = "CREATE TABLE IF NOT EXISTS bookings ("
                        + "booking_id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "customer_id INT,"
                        + "route_id INT,"
                        + "bus_id INT,"
                        + "seats_booked INT,"
                        + "booking_date DATE,"
                        + "FOREIGN KEY (customer_id) REFERENCES customers(cusID) ON DELETE CASCADE,"
                        + "FOREIGN KEY (route_id) REFERENCES routes(r_id) ON DELETE SET NULL,"
                        + "FOREIGN KEY (bus_id) REFERENCES buses(bus_id) ON DELETE SET NULL);";
                stmt.executeUpdate(createBookingsTable);

                String createAssignedRoutesTable = "CREATE TABLE IF NOT EXISTS assigned_routes ("
                        + "assignment_id INT AUTO_INCREMENT PRIMARY KEY,"
                        + "driver_id INT,"
                        + "route_id INT,"
                        + "bus_id INT,"
                        + "assigned_date DATE,"
                        + "FOREIGN KEY (driver_id) REFERENCES drivers(d_id) ON DELETE CASCADE,"
                        + "FOREIGN KEY (route_id) REFERENCES routes(r_id) ON DELETE SET NULL,"
                        + "FOREIGN KEY (bus_id) REFERENCES buses(bus_id) ON DELETE SET NULL);";
                stmt.executeUpdate(createAssignedRoutesTable);
                System.out.println("All tables checked/created successfully.");
            }

            while (true) {
                try {
                    System.out.println("\n******* Welcome to Shree Ganesh Tours and Travellers *******");
                    System.out.println("\n==== Main Menu ====");
                    System.out.println("1. Register");
                    System.out.println("2. Login");
                    System.out.println("3. Exit");
                    System.out.print("\nEnter your choice: ");
                    int ch = sc.nextInt();
                    sc.nextLine();

                    if (ch == 1) {
                        registerUser(sc, con);
                    } else if (ch == 2) {
                        loginUser(sc, con);
                    } else if (ch == 3) {
                        System.out.println("\nThank you for using Shree Ganesh Tours and Travellers!");
                        break;
                    } else {
                        System.out.println("Invalid choice. Please try again.");
                    }
                } catch (InputMismatchException e) {
                    System.err.println("Invalid input. Please enter a number.");
                    sc.nextLine();
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    public static void registerUser(Scanner sc, Connection con) throws SQLException {
        System.out.println("\n--- Register As ---");
        System.out.println("1. Customer");
        System.out.println("2. Driver");
        System.out.println("3. Back to Main Menu");
        System.out.print("\nEnter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1:
                System.out.println("\n--- Customer Registration ---");
                System.out.print("Enter Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Email: ");
                String email = sc.nextLine();
                System.out.print("Enter Contact No: ");
                String contact = sc.nextLine();
                System.out.print("Create Username: ");
                String username = sc.nextLine();
                System.out.print("Create Password: ");
                String password = sc.nextLine();

                String registerSQL = "INSERT INTO Customers(name, email, username, password, contact) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(registerSQL)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, username);
                    ps.setString(4, password);
                    ps.setString(5, contact);
                    ps.executeUpdate();
                    System.out.println("\nCustomer registration successful! Please login.");
                }
                break;
            case 2:
                System.out.println("\n--- Driver Registration ---");
                System.out.print("Enter Name: ");
                String dName = sc.nextLine();
                System.out.print("Enter License No: ");
                String license = sc.nextLine();
                System.out.print("Enter Contact No: ");
                String dContact = sc.nextLine();
                System.out.print("Create Username: ");
                String dUsername = sc.nextLine();
                System.out.print("Create Password: ");
                String dPassword = sc.nextLine();

                String driverRegisterSQL = "INSERT INTO drivers(name, license_no, username, password, contact) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(driverRegisterSQL)) {
                    ps.setString(1, dName);
                    ps.setString(2, license);
                    ps.setString(3, dUsername);
                    ps.setString(4, dPassword);
                    ps.setString(5, dContact);
                    ps.executeUpdate();
                    System.out.println("\nDriver registration successful! Please login.");
                }
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid Input!");
                break;
        }
    }

    public static void loginUser(Scanner sc, Connection con) throws SQLException {
        System.out.println("\n--- Login As ---");
        System.out.println("1. Customer");
        System.out.println("2. Driver");
        System.out.println("3. Admin");
        System.out.println("4. Back to Main Menu");
        System.out.print("\nEnter your choice: ");
        int ch1 = sc.nextInt();
        sc.nextLine();

        switch (ch1) {
            case 1: {
                System.out.print("Username: ");
                String username1 = sc.nextLine();
                System.out.print("Password: ");
                String password = sc.nextLine();

                String loginSQL = "SELECT cusID FROM customers WHERE username = ? AND password = ?;";
                try (PreparedStatement ps = con.prepareStatement(loginSQL)) {
                    ps.setString(1, username1);
                    ps.setString(2, password);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int customerId = rs.getInt("cusID");
                            System.out.println("\nLogin Successful!");
                            customerMenu(sc, con, customerId);
                        } else {
                            System.out.println("\nWrong Credentials!");
                        }
                    }
                }
                break;
            }
            case 2: {
                System.out.print("Username: ");
                String username1 = sc.nextLine();
                System.out.print("Password: ");
                String password = sc.nextLine();

                String loginSQL = "SELECT d_ID FROM drivers WHERE username = ? AND password = ?;";
                try (PreparedStatement ps = con.prepareStatement(loginSQL)) {
                    ps.setString(1, username1);
                    ps.setString(2, password);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int driverId = rs.getInt("d_ID");
                            System.out.println("\nLogin Successful!");
                            driverMenu(sc, con, driverId);
                        } else {
                            System.out.println("\nWrong Credentials!");
                        }
                    }
                }
                break;
            }
            case 3: {
                System.out.print("Username: ");
                String username1 = sc.nextLine();
                System.out.print("Password: ");
                String password = sc.nextLine();

                String loginSQL = "SELECT * FROM admin WHERE username = ? AND password = ?;";
                try (PreparedStatement ps = con.prepareStatement(loginSQL)) {
                    ps.setString(1, username1);
                    ps.setString(2, password);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("\nAdmin Login Successful!");
                            adminMenu(sc, con);
                        } else {
                            System.out.println("\nWrong Credentials!");
                        }
                    }
                }
                break;
            }
            case 4:
                System.out.println("Returning to Main Menu...");
                break;
            default:
                System.out.println("Invalid Input!");
                break;
        }
    }

    public static void customerMenu(Scanner sc, Connection con, int customerId) throws SQLException {
        while (true) {
            System.out.println("\n==== Customer Menu ====");
            System.out.println("1. Book Ticket");
            System.out.println("2. View My Tickets");
            System.out.println("3. Contact Us");
            System.out.println("4. Logout");
            System.out.print("\nEnter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- Available Routes ---");
                    try (Statement stmt = con.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT r_id, source, destination FROM routes;")) {
                        while (rs.next()) {
                            System.out.printf("Route ID: %d | From: %s | To: %s\n", rs.getInt("r_id"), rs.getString("source"), rs.getString("destination"));
                        }
                    }
                    System.out.print("\nEnter Route ID you want to travel: ");
                    int routeId = sc.nextInt();

                    System.out.println("\n--- Available Buses ---");
                    try (Statement stmt = con.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT bus_id, bus_number, type, capacity FROM buses;")) {
                        while (rs.next()) {
                            System.out.printf("Bus ID: %d | Number: %s | Type: %s | Capacity: %d\n", rs.getInt("bus_id"), rs.getString("bus_number"), rs.getString("type"), rs.getInt("capacity"));
                        }
                    }
                    System.out.print("\nEnter Bus ID you want to travel: ");
                    int busId = sc.nextInt();
                    System.out.print("Enter number of seats to book: ");
                    int seats = sc.nextInt();
                    sc.nextLine();

                    String bookingSQL = "INSERT INTO bookings(customer_id, route_id, bus_id, seats_booked, booking_date) VALUES(?,?,?,?,CURDATE());";
                    try (PreparedStatement ps = con.prepareStatement(bookingSQL)) {
                        ps.setInt(1, customerId);
                        ps.setInt(2, routeId);
                        ps.setInt(3, busId);
                        ps.setInt(4, seats);
                        ps.executeUpdate();
                        System.out.println("\nBooking Confirmed Successfully.");
                    }
                    break;
                case 2:
                    System.out.println("\n--- Your Booked Tickets ---");
                    String viewTicketsSQL = "SELECT b.booking_id, r.source, r.destination, bs.bus_number, b.seats_booked, b.booking_date "
                            + "FROM bookings b "
                            + "JOIN routes r ON b.route_id = r.r_id "
                            + "JOIN buses bs ON b.bus_id = bs.bus_id "
                            + "WHERE b.customer_id = ?";
                    try (PreparedStatement ps = con.prepareStatement(viewTicketsSQL)) {
                        ps.setInt(1, customerId);
                        try (ResultSet rs = ps.executeQuery()) {
                            boolean hasTickets = false;
                            while (rs.next()) {
                                hasTickets = true;
                                System.out.printf("Booking ID: %d | From: %s | To: %s | Bus: %s | Seats: %d | Date: %s\n",
                                        rs.getInt("booking_id"), rs.getString("source"), rs.getString("destination"),
                                        rs.getString("bus_number"), rs.getInt("seats_booked"), rs.getDate("booking_date"));
                            }
                            if (!hasTickets) {
                                System.out.println("No bookings found.");
                            }
                        }
                    }
                    break;
                case 3:
                    System.out.println("\nPhone-No: 8899765432\nEmail: CustomerCare@ShreeGanesh.com\n");
                    break;
                case 4:
                    System.out.println("\nLogged Out.");
                    return;
                default:
                    System.out.println("Invalid Input.");
                    break;
            }
        }
    }

    public static void driverMenu(Scanner sc, Connection con, int driverId) throws SQLException {
        while (true) {
            System.out.println("\n==== Driver's Menu ====");
            System.out.println("1. View My Assigned Routes");
            System.out.println("2. Logout");
            System.out.print("\nEnter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- Your Assigned Routes ---");
                    String assignedRoutesSQL = "SELECT r.source, r.destination, b.bus_number, a.assigned_date "
                            + "FROM assigned_routes a "
                            + "JOIN routes r ON a.route_id = r.r_id "
                            + "JOIN buses b ON a.bus_id = b.bus_id "
                            + "WHERE a.driver_id = ?";
                    try (PreparedStatement ps = con.prepareStatement(assignedRoutesSQL)) {
                        ps.setInt(1, driverId);
                        try (ResultSet rs = ps.executeQuery()) {
                            boolean hasRoutes = false;
                            while (rs.next()) {
                                hasRoutes = true;
                                System.out.printf("From: %s | To: %s | Bus: %s | Assigned Date: %s\n",
                                        rs.getString("source"), rs.getString("destination"),
                                        rs.getString("bus_number"), rs.getDate("assigned_date"));
                            }
                            if (!hasRoutes) {
                                System.out.println("No routes assigned to you.");
                            }
                        }
                    }
                    break;
                case 2:
                    System.out.println("\nLogged Out.");
                    return;
                default:
                    System.out.println("Invalid Input.");
                    break;
            }
        }
    }

    public static void adminMenu(Scanner sc, Connection con) throws SQLException {
        while (true) {
            System.out.println("\n==== Admin's Menu ====");
            System.out.println("1. View All Customers");
            System.out.println("2. View All Drivers");
            System.out.println("3. View All Routes");
            System.out.println("4. View All Bookings");
            System.out.println("5. Assign Route to Driver");
            System.out.println("6. Logout");
            System.out.print("\nEnter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- Customer Details ---");
                    String getCustomersSQL = "SELECT cusID, name, email, contact FROM customers;";
                    try (Statement stmt = con.createStatement();
                         ResultSet rs = stmt.executeQuery(getCustomersSQL)) {
                        while (rs.next()) {
                            System.out.printf("ID: %-4d | Name: %-20s | Email: %-25s | Contact: %s\n",
                                    rs.getInt("cusID"),
                                    rs.getString("name"),
                                    rs.getString("email"),
                                    rs.getString("contact"));
                        }
                    }
                    break;
                case 2:
                    System.out.println("\n--- Driver Details ---");
                    String getDriversSQL = "SELECT d_ID, name, license_no, contact FROM drivers;";
                    try (Statement stmt = con.createStatement();
                         ResultSet rs = stmt.executeQuery(getDriversSQL)) {
                        while (rs.next()) {
                            System.out.printf("ID: %-4d | Name: %-20s | License: %-15s | Contact: %s\n",
                                    rs.getInt("d_ID"),
                                    rs.getString("name"),
                                    rs.getString("license_no"),
                                    rs.getString("contact"));
                        }
                    }
                    break;
                case 3:
                    System.out.println("\n--- Route Details ---");
                    String getRoutesSQL = "SELECT r_id, source, destination FROM routes;";
                    try (Statement stmt = con.createStatement();
                         ResultSet rs = stmt.executeQuery(getRoutesSQL)) {
                        while (rs.next()) {
                            System.out.printf("ID: %-4d | Source: %-20s | Destination: %s\n",
                                    rs.getInt("r_id"),
                                    rs.getString("source"),
                                    rs.getString("destination"));
                        }
                    }
                    break;
                case 4:
                    System.out.println("\n--- All Bookings ---");
                    String bookingsSQL = "SELECT b.booking_id, c.name AS customer, r.source, r.destination, bs.bus_number, b.seats_booked, b.booking_date "
                            + "FROM bookings b "
                            + "JOIN customers c ON b.customer_id = c.cusID "
                            + "JOIN routes r ON b.route_id = r.r_id "
                            + "JOIN buses bs ON b.bus_id = bs.bus_id";
                    try (Statement stmt = con.createStatement();
                         ResultSet rs = stmt.executeQuery(bookingsSQL)) {
                        while (rs.next()) {
                            System.out.printf("ID: %d | Customer: %s | Route: %s -> %s | Bus: %s | Seats: %d | Date: %s\n",
                                    rs.getInt("booking_id"),
                                    rs.getString("customer"),
                                    rs.getString("source"),
                                    rs.getString("destination"),
                                    rs.getString("bus_number"),
                                    rs.getInt("seats_booked"),
                                    rs.getDate("booking_date"));
                        }
                    }
                    break;
                case 5:
                    System.out.print("Enter Driver ID: ");
                    int driverId = sc.nextInt();
                    System.out.print("Enter Route ID: ");
                    int routeId = sc.nextInt();
                    System.out.print("Enter Bus ID: ");
                    int busId = sc.nextInt();
                    sc.nextLine();

                    String assignSQL = "INSERT INTO assigned_routes(driver_id, route_id, bus_id, assigned_date) VALUES(?,?,?,CURDATE())";
                    try (PreparedStatement ps = con.prepareStatement(assignSQL)) {
                        ps.setInt(1, driverId);
                        ps.setInt(2, routeId);
                        ps.setInt(3, busId);
                        int rowsAffected = ps.executeUpdate();
                        if (rowsAffected > 0) {
                            System.out.println("Route assigned successfully!");
                        } else {
                            System.out.println("Failed to assign route. Check if IDs are correct.");
                        }
                    }
                    break;
                case 6:
                    System.out.println("\nAdmin Logged Out.");
                    return;
                default:
                    System.out.println("Invalid Input.");
                    break;
            }
        }
    }
}