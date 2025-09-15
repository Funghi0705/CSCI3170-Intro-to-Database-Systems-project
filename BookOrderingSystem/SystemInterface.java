package BookOrderingSystem;

import java.sql.*;
import java.util.Calendar;
import java.util.Scanner;
import java.util.Collections;
import java.io.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;

public class SystemInterface {
    private static final Scanner scanner = new Scanner(System.in);
    private static Connection connection;

    public static void handleSystemInterface(Connection conn) {
        connection = conn;
        String choice;
        do {
            System.out.println("\n<This is the system interface.>");
            System.out.println("-----------------------------------------");
            System.out.println("1. Create Table.");
            System.out.println("2. Delete Table.");
            System.out.println("3. Insert Data.");
            System.out.println("4. Set System Date.");
            System.out.println("5. Back to main menu.");
            System.out.print("Please enter your choice??.. ");

            choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    createTables();
                    break;
                case "2":
                    deleteTables();
                    break;
                case "3":
                    insertData();
                    break;
                case "4":
                    setSystemDate();
                    break;
                case "5":
                    return; // Go back to main menu in App.java
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        } while (!choice.equals("5"));
    }

    private static void createTables() {
        try (Statement stmt = connection.createStatement()) {
            if (!Database.existTable(connection, "book")) {
                stmt.execute("CREATE TABLE book (ISBN VARCHAR2(13) PRIMARY KEY, title VARCHAR2(100) NOT NULL, unit_price INTEGER NOT NULL CHECK (unit_price >= 0), no_of_copies INTEGER NOT NULL CHECK (no_of_copies >= 0))");
            } else {
                System.out.println("Info: Table 'book' already exists! skipping");
            }
            if (!Database.existTable(connection, "book_author")) {
                stmt.execute("CREATE TABLE book_author (ISBN VARCHAR2(13), author_name VARCHAR2(50) NOT NULL, CONSTRAINT fk_book FOREIGN KEY (ISBN) REFERENCES book(ISBN), CONSTRAINT uk_book_author UNIQUE (ISBN, author_name))");
            } else {
                System.out.println("Info: Table 'book_author' already exists! skipping");
            }
            if (!Database.existTable(connection, "customer")) {
                stmt.execute("CREATE TABLE customer (customer_id VARCHAR2(10) PRIMARY KEY, name VARCHAR2(50) NOT NULL, shipping_address VARCHAR2(200) NOT NULL, credit_card_no VARCHAR2(19))");
            } else {
                System.out.println("Info: Table 'customer' already exists! skipping");
            }
            if (!Database.existTable(connection, "orders")) {
                stmt.execute("CREATE TABLE orders (order_id VARCHAR2(8) PRIMARY KEY, o_date DATE NOT NULL, shipping_status CHAR(1) CHECK (shipping_status IN ('Y', 'N')), charge INTEGER NOT NULL CHECK (charge >= 0), customer_id VARCHAR2(10) NOT NULL, CONSTRAINT fk_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id))");
            } else {
                System.out.println("Info: Table 'orders' already exists! skipping");
            }
            if (!Database.existTable(connection, "ordering")) {
                stmt.execute("CREATE TABLE ordering (order_id VARCHAR2(8), ISBN VARCHAR2(13), quantity INTEGER NOT NULL CHECK (quantity >= 0), CONSTRAINT fk_order FOREIGN KEY (order_id) REFERENCES orders(order_id), CONSTRAINT fk_book_order FOREIGN KEY (ISBN) REFERENCES book(ISBN), CONSTRAINT uk_order_id_isbn UNIQUE (order_id, ISBN))");
            } else {
                System.out.println("Info: Table 'ordering' already exists! skipping");
            }
            System.out.println("Tables created successfully.");
        } catch (SQLException e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }
    }

    private static void deleteTables() {
        try (Statement stmt = connection.createStatement()) {
            if (Database.existTable(connection, "ordering")) {
                stmt.execute("DROP TABLE ordering");
            }
            if (Database.existTable(connection, "orders")) {
                stmt.execute("DROP TABLE orders");
            }
            if (Database.existTable(connection, "book_author")) {
                stmt.execute("DROP TABLE book_author");
            }
            if (Database.existTable(connection, "customer")) {
                stmt.execute("DROP TABLE customer");
            }
            if (Database.existTable(connection, "book")) {
                stmt.execute("DROP TABLE book");
            }
            System.out.println("Tables deleted successfully.");
        } catch (SQLException e) {
            System.out.println("Error deleting tables: " + e.getMessage());
        }
    }

    private static void insertData() {
        if (!(Database.existTable(connection, "ordering") &&
            Database.existTable(connection, "orders") &&
            Database.existTable(connection, "book_author") &&
            Database.existTable(connection, "customer") &&
            Database.existTable(connection, "book"))) {
                System.out.println("Error: Not all tables exist. Please create tables first.");
                return;
        }
        System.out.print("Please enter the folder path: ");
        String path = scanner.nextLine();
        File folder = new File(path);
        // This ordering of insertion is to respect foreign key constraint!! Do NOT modify!!!
        String[] fileOrder = {"book.txt", "book_author.txt", "customer.txt", "orders.txt", "ordering.txt"};
    
        if (folder.isDirectory()) {
            for (String filename : fileOrder) {
                File file = new File(folder, filename);
                if (file.isFile() && file.canRead()) {
                    System.out.println("Processing " + file.getName() + "...");
                    processFile(file);
                } else {
                    System.out.println("File " + filename + " not found or cannot be read.");
                }
            }
        } else {
            System.out.println("Invalid directory.");
        }
    }
    
    private static void processFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String tableName = file.getName().replace(".txt", "");
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                insertRow(tableName, data);
            }
        } catch (IOException e) {
            System.out.println("Error reading file " + file.getName() + ": " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error processing file " + file.getName() + ": " + e.getMessage());
        }
    }
    
    private static void insertRow(String tableName, String[] data) throws SQLException {
        String sql = "INSERT INTO " + tableName + " VALUES (" + String.join(", ", Collections.nCopies(data.length, "?")) + ")";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            for (int i = 1; i <= data.length; i++) {
                if (tableName.equals("orders") && i == 2) { // second column in orders is the date
                    pstmt.setDate(i, Date.valueOf(data[i - 1])); // format the date
                } else {
                    pstmt.setString(i, data[i - 1]);
                }
            }
            pstmt.executeUpdate();
        }
    }

    private static void setSystemDate() {
        System.out.print("Please Input the date (YYYYMMDD): ");
        String inputDate = scanner.nextLine();
        try {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
            formatter.setLenient(false);
            java.util.Date newDate = formatter.parse(inputDate);
    
            // check if newDate is before the current date
            if (newDate.before(App.systemDate) && !isSameDate(newDate, App.systemDate)) {
                System.out.println("The new system date cannot be earlier than the current system date.");
                return;
            }
    
            // check for the latest date in orders 
            String latestOrderDateQuery = "SELECT MAX(o_date) AS latest_order_date FROM orders";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(latestOrderDateQuery)) {
                if (rs.next()) {
                    java.sql.Date latestOrderDate = rs.getDate("latest_order_date");
                    System.out.println("Latest date in orders: " + new SimpleDateFormat("yyyy-MM-dd").format(latestOrderDate));
                    if (latestOrderDate != null && newDate.before(latestOrderDate) && !isSameDate(newDate, latestOrderDate)) {
                        System.out.println("The new system date cannot be earlier than the latest order date.");
                        return;
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error retrieving the latest order date: " + e.getMessage());
                return;
            }
    
            App.systemDate = newDate;
            System.out.println("Today is " + new SimpleDateFormat("yyyy-MM-dd").format(newDate));
    
        } catch (ParseException e) {
            System.out.println("Invalid date format. Please use the format YYYYMMDD.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    private static boolean isSameDate(java.util.Date date1, java.util.Date date2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(date1);
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }
}
