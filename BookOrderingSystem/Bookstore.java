package BookOrderingSystem;

import java.sql.*;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Bookstore {
    private static final Scanner scanner = App.SCANNER;
    private static Connection connection;

    public static void handleBookstoreInterface(Connection conn) {
        connection = conn;
        String choice;
        do {
            System.out.println("\n<This is the bookstore interface.>");
            System.out.println("-----------------------------------------");
            System.out.println("1. Order Update.");
            System.out.println("2. Order Query.");
            System.out.println("3. N most Popular Book Query.");
            System.out.println("4. Back to main menu.");
            System.out.print("Please enter your choice??.. ");

            choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    orderUpdate();
                    break;
                case "2":
                    orderQuery();
                    break;
                case "3":
                    nMostPopularBookQuery();
                    break;
                case "4":
                    return; // Go back to main menu in App.java
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        } while (true);
    }

    private static void orderQuery() {
        System.out.print("Please input the Month for Order Query (e.g.2005-09): ");
        String date  = scanner.nextLine();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            YearMonth parsedDate = YearMonth.parse(date, formatter);

            String getOrders = "SELECT ORDER_ID, CUSTOMER_ID, O_DATE, CHARGE FROM (SELECT * FROM ORDERS O WHERE TO_CHAR(O_DATE, 'YYYY-MM') = ? AND O.SHIPPING_STATUS = 'Y')";

            PreparedStatement get = connection.prepareStatement(getOrders);
            get.setString(1, parsedDate.toString());
            ResultSet resultSet = get.executeQuery();
            int totalCharge = 0;
            int recordIndex = 1;
            while (resultSet.next()) {
                String orderId = resultSet.getString("ORDER_ID");
                String customerId = resultSet.getString("CUSTOMER_ID");
                String oDate = resultSet.getString("O_DATE");
                DateTimeFormatter originalFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
                LocalDateTime dateTime = LocalDateTime.parse(oDate, originalFormat);
                String formattedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                int charge = resultSet.getInt("CHARGE");
                totalCharge += charge;

                System.out.println();
                System.out.println();

                System.out.println("Record : " + recordIndex);
                System.out.println("order_id : " + orderId);
                System.out.println("customer_id : " + customerId);
                System.out.println("date : " + formattedDate);
                System.out.println("charge : " + charge);

                recordIndex++;
            }
            if (recordIndex == 1) {
                System.out.println();
                System.out.println();
                System.out.println("No records found.");
            }
            System.out.println();
            System.out.println();

            System.out.println("Total Charge of the month is " + totalCharge);
        } catch (DateTimeException e) {
            System.out.println("[Error]: Invalid date format.");
        } catch (SQLException e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }

    private static void orderUpdate() {
        System.out.print("Please input the order ID: ");
        String orderId = scanner.nextLine();

        String findOrder = "SELECT COUNT(*) AS ORDERED_COUNT FROM ORDERS O1, ORDERING O2 WHERE O1.SHIPPING_STATUS = 'N' AND O1.ORDER_ID = O2.ORDER_ID AND O1.ORDER_ID = ? AND O2.QUANTITY >= 1";
        try {
            PreparedStatement find = connection.prepareStatement(findOrder);
            find.setString(1, orderId);
            ResultSet rs = find.executeQuery();
            if (!rs.next()) {
                System.out.println("[Error]: Order not found.");
                return;
            }

            int count = rs.getInt("ORDERED_COUNT");
            if (count == 0) {
                System.out.println("[Error]: Order not found.");
                return;
            }
            System.out.println("the Shipping status of " + orderId + " is N and " + count + " books ordered");
            System.out.print("Are you sure to update the shipping status? (Yes=Y) ");
            String choice = scanner.nextLine();
            if (!choice.equals("Y")) {
                System.out.println("[Info]: Operation cancelled.");
                return;
            }

            String updateOrder = "UPDATE ORDERS SET SHIPPING_STATUS = 'Y' WHERE ORDER_ID =?";
            PreparedStatement update = connection.prepareStatement(updateOrder);
            update.setString(1, orderId);
            int rowAffected = update.executeUpdate();
            if (rowAffected == 1) {
                System.out.println("Updated shipping status");
            } else {
                System.out.println("[Error]: Update failed" );
            }
        } catch (Exception e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }

    private static void nMostPopularBookQuery() {
        String nQuery = "SELECT ODG.ISBN, B.TITLE, ODG.TOTAL FROM BOOK B, (SELECT ISBN, SUM(QUANTITY) AS TOTAL FROM ORDERING OD GROUP BY OD.ISBN ORDER BY TOTAL DESC) ODG, (SELECT DISTINCT TOTAL FROM (SELECT SUM(QUANTITY) AS TOTAL FROM ORDERING OD GROUP BY OD.ISBN ORDER BY TOTAL DESC) TEMP WHERE ROWNUM <= ? ORDER BY TOTAL DESC) TOP_N WHERE ODG.TOTAL = TOP_N.TOTAL AND B.ISBN = ODG.ISBN ORDER BY ODG.TOTAL DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(nQuery);
            System.out.print("Please input the N popular books number: ");
            int N = Integer.parseInt((scanner.nextLine()));
            if (N <= 0) {
                System.out.println("[Error]: N must be a positive integer.");
                return;
            }
            stmt.setInt(1, N);
            ResultSet rs = stmt.executeQuery();
            String tableFormat = "%-13s %-40s %-10s";
            System.out.printf((tableFormat) + "%n", "ISBN", "TITLE", "COPIES");
            while (rs.next()) {
                String isbn = rs.getString("ISBN");
                String title = rs.getString("TITLE");
                int copies = rs.getInt("TOTAL");
                System.out.printf((tableFormat) + "%n",isbn , title, copies);
            }
        } catch (NumberFormatException e) {
            System.out.println("[Error]: " + "Invalid number format");
        } catch (Exception e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }
}
