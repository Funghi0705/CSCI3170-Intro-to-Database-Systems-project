package BookOrderingSystem;

import java.sql.*;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class Customer {
    private static final Scanner scanner = new Scanner(System.in);
    private static Connection connection;

    public static void handleCustomerInterface(Connection conn) {
        connection = conn;
        String choice;
        try {
            do {
                System.out.println("\n<This is the customer interface.>");
                System.out.println("-----------------------------------------");
                System.out.println("1. Book Search.");
                System.out.println("2. Order Creation.");
                System.out.println("3. Order Altering.");
                System.out.println("4. Order Query.");
                System.out.println("5. Back to main menu.");
                System.out.print("What is your choice??.. ");

                choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        bookSearch();
                        break;
                    case "2":
                        connection.setAutoCommit(false);
                        createOrder();
                        connection.setAutoCommit(true);
                        break;
                    case "3":
                        orderAltering();
                        break;
                    case "4":
                        orderQuery();
                        break;
                    case "5":
                        return; // Go back to main menu in App.java
                    default:
                        System.out.println("Invalid choice. Please try again.");
                        break;
                }
            } while (!choice.equals("5"));
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void bookSearch() {
        String choice;
        do {
            System.out.println("\nWhat do u want to search??");
            System.out.println("1 ISBN");
            System.out.println("2 Book Title");
            System.out.println("3 Author Name");
            System.out.println("4 Exit");
            System.out.print("Your choice?... ");

            choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    ISBN();
                    break;
                case "2":
                    BookTitle();
                    break;
                case "3":
                    AuthorName();
                    break;
                case "4":
                    return; 
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        } while (!choice.equals("4"));
    }

    private static void ISBN() {
        System.out.print("Input the ISBN: ");
        String ISBNinput = scanner.nextLine();
        try {
            String query = "SELECT B.ISBN, B.TITLE, B.UNIT_PRICE, B.NO_OF_COPIES, A.AUTHOR_NAME " +
                            "FROM BOOK B, BOOK_AUTHOR A " +
                            "WHERE B.ISBN = A.ISBN " +
                            "AND B.ISBN = ? " +
                            "ORDER BY B.TITLE ASC, B.ISBN ASC, A.AUTHOR_NAME ASC ";

            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, ISBNinput);
            ResultSet resultSet = statement.executeQuery();
            int recordindex = 1;

            if (resultSet.next()) {
                System.out.println("\nRecord " + recordindex);
                String ISBN = resultSet.getString("ISBN");
                String Title = resultSet.getString("TITLE");
                int unitPrice = resultSet.getInt("UNIT_PRICE");
                int noOfCopies = resultSet.getInt("NO_OF_COPIES");

                System.out.println("ISBN: " + ISBN);
                System.out.println("Book Title:" + Title);
                System.out.println("Unit Price:" + unitPrice);
                System.out.println("No. of Available:" + noOfCopies);
                System.out.println("Authors:");

                int authorindex = 1;
                do {
                    String authorName = resultSet.getString("AUTHOR_NAME");
                    System.out.println(authorindex + " :" + authorName);
                    authorindex++;
                } while (resultSet.next());
                recordindex++;
            } else {
                System.out.println("cannot query the book");
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }

    private static void BookTitle() {
        System.out.print("Input the Book Title: ");
        String Titleinput = scanner.nextLine();
        try {
            String query = "SELECT B.ISBN, B.TITLE, B.UNIT_PRICE, B.NO_OF_COPIES, A.AUTHOR_NAME " +
                            "FROM BOOK B, BOOK_AUTHOR A " +
                            "WHERE B.ISBN = A.ISBN " +
                            "AND B.TITLE LIKE ? " +
                            "ORDER BY CASE WHEN B.TITLE = ? THEN 0 ELSE 1 END, B.TITLE ASC, B.ISBN ASC, A.AUTHOR_NAME ASC ";

            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, Titleinput);
            statement.setString(2, Titleinput);
            ResultSet resultSet = statement.executeQuery();
            int recordindex = 1;
            String lastrow = null;
            int authorindex = 1;

            while (resultSet.next()) {
                String ISBN = resultSet.getString("ISBN");
                if (ISBN.equals(lastrow)) {
                    String authorName = resultSet.getString("AUTHOR_NAME");
                    System.out.println(authorindex + " :" + authorName);
                    authorindex++;
                    lastrow = ISBN;
                } else {
                    authorindex = 1;
                    System.out.println("\nRecord " + recordindex);
                    String Title = resultSet.getString("TITLE");
                    int unitPrice = resultSet.getInt("UNIT_PRICE");
                    int noOfCopies = resultSet.getInt("NO_OF_COPIES");

                    System.out.println("ISBN: " + ISBN);
                    System.out.println("Book Title:" + Title);
                    System.out.println("Unit Price:" + unitPrice);
                    System.out.println("No. of Available:" + noOfCopies);
                    System.out.println("Authors:");
                    
                    String authorName = resultSet.getString("AUTHOR_NAME");
                    System.out.println(authorindex + " :" + authorName);
                    authorindex++;
                    lastrow = ISBN;
                    recordindex++;
                }
            }   

            if (recordindex == 1) {
                System.out.println("cannot query the book");
            }

        } catch (SQLException e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }

    private static void AuthorName() {
        System.out.print("Input the Author Name: ");
        String Authorinput = scanner.nextLine();
        try {
            String query = "SELECT B.ISBN, B.TITLE, B.UNIT_PRICE, B.NO_OF_COPIES, A.AUTHOR_NAME " +
                            "FROM BOOK B, BOOK_AUTHOR A " +
                            "WHERE B.ISBN = A.ISBN AND B.ISBN IN (SELECT A.ISBN FROM BOOK_AUTHOR A WHERE A.AUTHOR_NAME LIKE ? ) " +
                            "ORDER BY B.TITLE ASC, B.ISBN ASC, A.AUTHOR_NAME ASC ";

            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, Authorinput);
            ResultSet resultSet = statement.executeQuery();
            int recordindex = 1;
            String lastrow = null;
            int authorindex = 1;

            while (resultSet.next()) {
                String ISBN = resultSet.getString("ISBN");
                if (ISBN.equals(lastrow)) {
                    String authorName = resultSet.getString("AUTHOR_NAME");
                    System.out.println(authorindex + " :" + authorName);
                    authorindex++;
                    lastrow = ISBN;
                } else {
                    authorindex = 1;
                    System.out.println("\nRecord " + recordindex);
                    String Title = resultSet.getString("TITLE");
                    int unitPrice = resultSet.getInt("UNIT_PRICE");
                    int noOfCopies = resultSet.getInt("NO_OF_COPIES");

                    System.out.println("ISBN: " + ISBN);
                    System.out.println("Book Title:" + Title);
                    System.out.println("Unit Price:" + unitPrice);
                    System.out.println("No. of Available:" + noOfCopies);
                    System.out.println("Authors:");
                    
                    String authorName = resultSet.getString("AUTHOR_NAME");
                    System.out.println(authorindex + " :" + authorName);
                    authorindex++;
                    lastrow = ISBN;
                    recordindex++;
                }
            }   

            if (recordindex == 1) {
                System.out.println("cannot query the book");
            }

        } catch (SQLException e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }

    private static void orderAltering() {
        System.out.print("Please enter the OrderID that you want to change: ");
        String orderID = scanner.nextLine();
    
        try {
            // get order details
            String orderQuery = "SELECT shipping_status, charge, customer_id FROM orders WHERE order_id = ?";
            PreparedStatement orderStmt = connection.prepareStatement(orderQuery);
            orderStmt.setString(1, orderID);
            ResultSet orderRs = orderStmt.executeQuery();

            // check the shipping status first
            if (!orderRs.next() || orderRs.getString("shipping_status").equals("Y")) {
                System.out.println("The order is already shipped or does not exist.");
                return;
            }

            String status = orderRs.getString("shipping_status");
            int charge = orderRs.getInt("charge");
            String customerID = orderRs.getString("customer_id");
            System.out.println("order_id:" + orderID + "  shipping:" + status + "  charge=" + charge + "  customerId=" + customerID);
            
            // display books in the order
            String booksQuery = "SELECT ISBN, quantity FROM ordering WHERE order_id = ?";
            PreparedStatement booksStmt = connection.prepareStatement(booksQuery);
            booksStmt.setString(1, orderID);
            ResultSet booksRs = booksStmt.executeQuery();
    
            int index = 1;
            List<String> isbns = new ArrayList<>();
            List<Integer> quantities = new ArrayList<>();
            while (booksRs.next()) {
                isbns.add(booksRs.getString("ISBN"));
                quantities.add(booksRs.getInt("quantity"));
                System.out.println("book no: " + index + " ISBN = " + booksRs.getString("ISBN") + " quantity = " + booksRs.getInt("quantity"));
                index++;
            }
            
            // select book
            System.out.println("Which book you want to alter (input book no.): ");
            int bookChoice;
            try {
                bookChoice = Integer.parseInt(scanner.nextLine()) - 1;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                return;
            }
            if (bookChoice < 0 || bookChoice >= isbns.size()) {
                System.out.println("Invalid book number.");
                return;
            }
            String selectedISBN = isbns.get(bookChoice);
            int oldQuantity = quantities.get(bookChoice);
    
            System.out.println("input add or remove: ");
            String action = scanner.nextLine();
            if (!(action.equalsIgnoreCase("add") || action.equalsIgnoreCase("remove"))) {
                System.out.println("Invalid action.");
                return;
            }
    
            // update quantities
            String bookQuantityQuery = "SELECT no_of_copies, unit_price FROM book WHERE ISBN = ?";
            PreparedStatement bookQuantityStmt = connection.prepareStatement(bookQuantityQuery);
            bookQuantityStmt.setString(1, selectedISBN);
            ResultSet bookQuantityRs = bookQuantityStmt.executeQuery();
            if (!bookQuantityRs.next()) {
                System.out.println("Book not found.");
                return;
            }
            int currentCopies = bookQuantityRs.getInt("no_of_copies");
            int pricePerUnit = bookQuantityRs.getInt("unit_price");
    
            System.out.print("Input the number: ");

            int quantity;
            try {
                quantity = Integer.parseInt(scanner.nextLine());
                if (quantity <= 0) {
                    System.out.println("Invalid input. Please enter a positive integer.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                return;
            }

            boolean orderAltered = false;
    
            if (action.equalsIgnoreCase("add")) {
                if (quantity <= currentCopies) {
                    System.out.println("Update is ok!");
                    updateBookStock(selectedISBN, currentCopies - quantity);
                    updateOrderDetails(orderID, selectedISBN, quantity, pricePerUnit);
                    orderAltered = true;
                } else {
                    System.out.println("Not enough copies available to add to the order.");
                }
            } else if (action.equalsIgnoreCase("remove")) {
                if (quantity <= oldQuantity) {
                    System.out.println("Update is ok!");
                    updateBookStock(selectedISBN, currentCopies + quantity);
                    updateOrderDetails(orderID, selectedISBN, -quantity, pricePerUnit);
                    orderAltered = true;
                } else {
                    System.out.println("Not enough quantity to be removed from the order.");
                }
            }

            if (orderAltered) {
                orderRs = orderStmt.executeQuery();
                orderRs.next();
                status = orderRs.getString("shipping_status");
                charge = orderRs.getInt("charge");
                customerID = orderRs.getString("customer_id");
                System.out.println("order_id:" + orderID + "  shipping:" + status + "  charge=" + charge + "  customerId=" + customerID);

                booksRs = booksStmt.executeQuery();
                quantities.set(bookChoice, quantity);

                index = 1;
                while (booksRs.next()) {
                    System.out.println("book no: " + index + " ISBN = " + booksRs.getString("ISBN") + " quantity = " + booksRs.getInt("quantity"));
                    index++;
                }
            }
        } catch (SQLException e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }
    
    private static void updateBookStock(String ISBN, int newQuantity) throws SQLException {
        String updateBook = "UPDATE book SET no_of_copies = ? WHERE ISBN = ?";
        PreparedStatement updateBookStmt = connection.prepareStatement(updateBook);
        updateBookStmt.setInt(1, newQuantity);
        updateBookStmt.setString(2, ISBN);
        updateBookStmt.executeUpdate();
    }
    
    private static void updateOrderDetails(String orderID, String ISBN, int quantityChange, int unitPrice) throws SQLException {
        String updateOrdering = "UPDATE ordering SET quantity = quantity + ? WHERE order_id = ? AND ISBN = ?";
        PreparedStatement updateOrderingStmt = connection.prepareStatement(updateOrdering);
        updateOrderingStmt.setInt(1, quantityChange);
        updateOrderingStmt.setString(2, orderID);
        updateOrderingStmt.setString(3, ISBN);
        updateOrderingStmt.executeUpdate();
        System.out.println("update done!!");
    
        String updateOrder = "UPDATE orders SET charge = charge + ?, o_date = ? WHERE order_id = ?";
        PreparedStatement updateOrderStmt = connection.prepareStatement(updateOrder);
        // handle the unit shipping charge
        updateOrderStmt.setInt(1, quantityChange * unitPrice + quantityChange * 10);
        System.out.println("updated charge");
        updateOrderStmt.setDate(2, new java.sql.Date(App.systemDate.getTime()));
        updateOrderStmt.setString(3, orderID);
        updateOrderStmt.executeUpdate();

        // check if the order has at least ordered one book
        String checkQuantity = "SELECT * FROM ORDERING OD, ORDERS O WHERE OD.ORDER_ID = O.ORDER_ID AND OD.ORDER_ID = ? AND OD.QUANTITY >= 1";
        PreparedStatement checkQuantityStmt = connection.prepareStatement(checkQuantity);
        checkQuantityStmt.setString(1, orderID);
        ResultSet rs = checkQuantityStmt.executeQuery();
        if (!rs.next()) {
            updateOrder = "UPDATE orders SET charge = 0 WHERE order_id = ?";
            updateOrderStmt = connection.prepareStatement(updateOrder);
            updateOrderStmt.setString(1, orderID);
            updateOrderStmt.executeUpdate();
        }
    }

    private static void orderQuery() {
        System.out.print("Please input Customer ID: ");
        String customerID = scanner.nextLine();
        System.out.print("Please Input the Year: ");
        String year = scanner.nextLine();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy");
            Year parsedYear = Year.parse(year, formatter);

            String query = "SELECT" +
                    "  O.ORDER_ID, O.O_DATE, B.ISBN, OD.QUANTITY, O.CHARGE, O.SHIPPING_STATUS\n" +
                    "FROM\n" +
                    "  ORDERS O, ORDERING OD, BOOK B\n" +
                    "WHERE\n" +
                    "  O.CUSTOMER_ID = ? AND\n" +
                    "  OD.ORDER_ID = O.ORDER_ID AND\n" +
                    "  TO_CHAR(O.O_DATE, 'YYYY') = ? AND\n" +
                    "  OD.ISBN = B.ISBN\n" +
                    "ORDER BY O.ORDER_ID";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, customerID);
            stmt.setString(2, parsedYear.toString());

            ResultSet rs = stmt.executeQuery();

            int orderIndex = 0;
            int bookIndex = 1;
            String orderID = null;
            int charge = -1;
            String shipping = null;
            while (rs.next()) {
                String currentID = rs.getString("ORDER_ID");
                String ISBN = rs.getString("ISBN");
                int quantity = rs.getInt("QUANTITY");

                if (Objects.equals(currentID, orderID)) {
                    bookIndex++;
                } else {
                    if (orderIndex!= 0) {
                        // handle the last record
                        System.out.println("charge : " + charge + " ");
                        System.out.println("shipping status :  " + shipping);
                    }

                    bookIndex = 1;
                    orderIndex += 1;
                    orderID = currentID;

                    String o_date = rs.getString("O_DATE");
                    DateTimeFormatter originalFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
                    LocalDateTime dateTime = LocalDateTime.parse(o_date, originalFormat);
                    String date = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    shipping = rs.getString("SHIPPING_STATUS");
                    charge = rs.getInt("CHARGE");

                    System.out.println("\nRecord : " + orderIndex);
                    System.out.println("OrderID : " + currentID);
                    System.out.println("OrderDate : " + date);
                }

                System.out.print("book no: " + bookIndex + " ");
                System.out.print("ISBN = " + ISBN + " ");
                System.out.println("quantity = " + quantity);
            }

            if (orderIndex == 0) {
                System.out.println("[Info]: No orders found");
                return;
            }

            // handle the last record
            System.out.println("charge : " + charge + " ");
            System.out.println("shipping status :  " + shipping);
        } catch (DateTimeException e) {
            System.out.println("[Error]: Invalid date format");
        } catch (SQLException e) {
            System.out.println("[Error]: " + e.getMessage());
        }
    }

    private static void createOrder() {
        System.out.print("Please enter your customerID??");
        String customerID = scanner.nextLine();

        try {
            String findCustomer = "SELECT * FROM customer WHERE customer_id = ?";
            PreparedStatement stmt = connection.prepareStatement(findCustomer);
            stmt.setString(1, customerID);
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Invalid customer ID. Order creation failed.");
                return;
            }

            System.out.println(">> What books do you want to order??");
            System.out.println(">> Input ISBN and then the quantity.");
            System.out.println(">> You can press \"L\" to see ordered list, or \"F\" to finish ordering.");

            int maxOrderID = 1;
            String maxOrderIDQuery = "SELECT MAX(order_id) AS max_oid FROM orders";
            Statement maxOrderIDStatement = connection.createStatement();
            ResultSet maxOrderIDResult = maxOrderIDStatement.executeQuery(maxOrderIDQuery);
            if (maxOrderIDResult.next()) {
                maxOrderID = maxOrderIDResult.getInt("max_oid") + 1;
            }

            String formattedoID = String.format("%08d", maxOrderID);
            java.sql.Date sqlDate = new java.sql.Date(App.systemDate.getTime());

            String insertOrder = "INSERT INTO orders (order_id, o_date, shipping_status, charge, customer_id) " +
                    "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertOrderStatement = connection.prepareStatement(insertOrder);
            insertOrderStatement.setString(1, formattedoID);
            insertOrderStatement.setDate(2, sqlDate);
            insertOrderStatement.setString(3, "N");
            insertOrderStatement.setDouble(4, 0.0);
            insertOrderStatement.setString(5, customerID);
            insertOrderStatement.executeUpdate();

            ArrayList<String[]> tempOrderings = new ArrayList<String[]>();
            HashSet<String> tempISBNs = new HashSet<String>();

            int totalBookPrice = 0;
            int totalQuantity = 0;
            int noOfCopies = 0;
            while (true) {
                String isbn;
                int unitPrice = 0;
                do {
                    System.out.print("Please enter the book's ISBN: ");
                    isbn = scanner.nextLine();

                    if (isbn.equals("L")) {
                        System.out.println("ISBN          Number:");
                        for (String[] ordering : tempOrderings) {
                            System.out.println(ordering[0] + "   " + ordering[1]);
                        }
                        continue;
                    }
                    if (isbn.equals("F")) {
                        handleOrderCheckout(totalBookPrice, totalQuantity, formattedoID);
                        return;
                    }

                    String checkISBN = "SELECT * FROM book WHERE ISBN = ?";
                    PreparedStatement checkISBNStatement = connection.prepareStatement(checkISBN);
                    checkISBNStatement.setString(1, isbn);
                    ResultSet resultSet = checkISBNStatement.executeQuery();
                    if (!resultSet.next()) {
                        System.out.println("[Error]: Invalid ISBN.");
                        continue;
                    }
                    if (tempISBNs.contains(isbn)) {
                        System.out.println("[Error]: You have already ordered this book. Please select other books.");
                        continue;
                    }
                    unitPrice = resultSet.getInt("unit_price");
                    noOfCopies = resultSet.getInt("no_of_copies");
                    break;
                } while (true);

                String quantity;
                int parsedQuantity;
                do {
                    System.out.print("Please enter the quantity of the order: ");
                    quantity = scanner.nextLine();
                    if (quantity.equals("L")) {
                        System.out.println("ISBN          Number:");
                        for (String[] ordering : tempOrderings) {
                            System.out.println(ordering[0] + "   " + ordering[1]);
                        }
                        continue;
                    }
                    if (quantity.equals("F")) {
                        handleOrderCheckout(totalBookPrice, totalQuantity, formattedoID);
                        return;
                    }
                    try {
                        parsedQuantity = Integer.parseInt(quantity);
                    } catch (NumberFormatException e) {
                        System.out.println("[Error]: Invalid quantity format.");
                        continue;
                    }

                    if (parsedQuantity <= 0) {
                        System.out.println("[Error]: Quantity must be an positive integer.");
                        continue;
                    }
                    if (parsedQuantity > noOfCopies) {
                        System.out.println("[Error]: Only " + noOfCopies + " copies of this book can be ordered. Please try again.");
                        continue;
                    }

                    break;
                } while (true);

                String insertOrdering = "INSERT INTO ordering (order_id, ISBN, quantity) VALUES (?, ?, ?)";
                PreparedStatement insertOrderingStatement = connection.prepareStatement(insertOrdering);
                insertOrderingStatement.setString(1, formattedoID);
                insertOrderingStatement.setString(2, isbn);
                insertOrderingStatement.setInt(3, parsedQuantity);
                insertOrderingStatement.executeUpdate();

                String updateCopies = "UPDATE book SET no_of_copies = no_of_copies - ? WHERE ISBN = ?";
                PreparedStatement updateCopiesStatement = connection.prepareStatement(updateCopies);
                updateCopiesStatement.setInt(1, parsedQuantity);
                updateCopiesStatement.setString(2, isbn);
                updateCopiesStatement.executeUpdate();

                tempOrderings.add(new String[]{isbn, quantity});
                totalBookPrice += parsedQuantity * unitPrice;
                totalQuantity += parsedQuantity;
                tempISBNs.add(isbn);
            }
        } catch (Exception e) {
            System.out.println("[Error]: " + e.getMessage());
            try {
                connection.rollback();
            } catch (Exception e2) {
                System.out.println("[Error in rollback]: " + e.getMessage());
            }
            System.out.println("[Info]: The whole order has been cancelled.");
        }
    }

    private static void handleOrderCheckout(int totalBookPrice, int totalQuantity, String formattedoID) throws SQLException {
        if (totalQuantity == 0) {
            connection.rollback(); // cancel the inserted order
            return;
        }

        // update the charge of the new order
        final int unitShippingCharge = 10;
        final int handlingCharge = 10;
        int charge = totalBookPrice + totalQuantity * unitShippingCharge + handlingCharge;
        String updateChargeSQL = "UPDATE orders SET charge =? WHERE order_id =?";
        PreparedStatement updateCharge = connection.prepareStatement(updateChargeSQL);
        updateCharge.setInt(1, charge);
        updateCharge.setString(2, formattedoID);
        updateCharge.executeUpdate();
    }
}