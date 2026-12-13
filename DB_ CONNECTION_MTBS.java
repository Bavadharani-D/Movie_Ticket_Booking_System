package movie_Ticket_Booking;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
	private static final String DB_URL = "jdbc:mysql://localhost:3306/movie_booking_db";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "Bava*@123";
	
	public static Connection getConnection(){
		 Connection conn = null;
	        try {
	            Class.forName("com.mysql.cj.jdbc.Driver");
	            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
	        } catch (Exception e) {
	            System.out.println("❌ Database Connection Failed: " + e.getMessage());
	        }
	        return conn;
	    }
	
public static void main(String[] args) {
    Connection testConn = getConnection();
    if (testConn != null) {
        System.out.println("✅ Database Connection Successful!");
        try {
            testConn.close(); 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
}
	

