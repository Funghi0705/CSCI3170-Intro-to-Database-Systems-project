package BookOrderingSystem;

import java.sql.*;
import java.util.Scanner;
import java.text.SimpleDateFormat; // for date
import java.util.Date; // for date

public class App {
  public static final Scanner SCANNER = new Scanner(System.in);
  public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
  public static final SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
  public static Date systemDate = new Date();

  public static void main(String[] args) {
    Connection conn = null;
    try {
      conn = Database.connection();
      showMenu(conn);
    } catch (Exception e) {
      System.out.println(e.getMessage());
      System.exit(0);
    } finally {
      try {
        if (conn != null) {
          conn.close();
          if (conn.isClosed()) {
            System.out.println("[Info]: Database connection closed successfully!");
          }
        }
      } catch (Exception e) {
        System.out.println(e.getMessage());
        System.exit(0);
      }
    }
  }

  public static void showMenu(Connection conn) {
    while (true) {
        System.out.println("\nThe System Date is now: " + dateFormat.format(systemDate));
        System.out.println("<This is the Book Ordering System.>");
        System.out.println("-----------------------------------------");
        System.out.println("1. System interface.");
        System.out.println("2. Customer interface.");
        System.out.println("3. Bookstore interface.");
        System.out.println("4. Show System Date.");
        System.out.println("5. Quit the system......");
        System.out.print("\nPlease enter your choice??..");

        String choice = SCANNER.nextLine();
        switch (choice) {
            case "1":
                SystemInterface.handleSystemInterface(conn);
                break;
            case "2":
                Customer.handleCustomerInterface(conn);
                break;
            case "3":
                Bookstore.handleBookstoreInterface(conn);
                break;
            case "4":
                System.out.println("Current System Date: " + dateFormat.format(systemDate));
                break;
            case "5":
                System.out.println("Exiting system...");
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
                break;
        }
    }
  }

}
