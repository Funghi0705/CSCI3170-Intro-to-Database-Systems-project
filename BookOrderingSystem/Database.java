package BookOrderingSystem;

import java.sql.*;
import java.util.Objects;

public class Database {

  public static String dbAddress = "jdbc:oracle:thin://@db18.cse.cuhk.edu.hk:1521/oradb.cse.cuhk.edu.hk";
  public static String dbUsername = "h013";
  public static String dbPassword = "KloiWeta";

  public static Connection connection() {
    System.out.println("[Info]: Connecting to database...");

    Connection con = null;
    try {
      Class.forName("oracle.jdbc.OracleDriver");
      con = DriverManager.getConnection(dbAddress, dbUsername, dbPassword);
      System.out.println("[Info]: Database Connected!.");
    } catch (ClassNotFoundException e) {
      System.out.println("[Error]: Java DB Driver not found!!");
      System.out.println(e.getMessage());
      System.exit(0);
    } catch (SQLException e) {
      System.out.println("[Error]: SQL Exception!!");
      System.out.println(e.getMessage());
      System.exit(0);
    }
    return con;
  }

  public static boolean existTable(Connection conn, String tableName) {
    ResultSet rs = null;
    try {
        DatabaseMetaData dbm = conn.getMetaData();
        rs = dbm.getTables(null, null, tableName.toUpperCase(), new String[] {"TABLE"});
        return rs.next();  // true means the table exists.
    } catch (SQLException e) {
        System.out.println("Database error: " + e.getMessage());
        return false;
    } finally {
        try {
            if (rs != null) rs.close();
        } catch (SQLException e) {
            System.out.println("Error closing ResultSet: " + e.getMessage());
        }
    }
}
}