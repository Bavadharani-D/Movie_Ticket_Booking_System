package movie_Ticket_Booking;
import java.util.*;
import java.sql.*;

class Movie{
	private String id;
	private String name;
	private String language;
	private double ticket_price;
	private int available_seats;
	public Movie(String id,String name,String language,double ticket_price,int available_seats){
		this.id= id;
		this.name = name;
		this.language = language;
		this.ticket_price= ticket_price;
		this.available_seats =available_seats;
	}
	public String get_Movie_Id() {
		return this.id;
	}
	public String get_Movie_name() {
		return this.name;
		
	}
	public String get_Language() {
		return this.language;
	
	}
	public double get_Ticket_Price() {
		return this.ticket_price;
		
	}
	public int get_Available_Seats() {
		return this.available_seats;
	}
	public void set_Available_Seats(int availableSeats) {
		this.available_seats = availableSeats; 
	}
	public void display_Movies() {
		System.out.println("Movie name: "+this.name);
		System.out.println("Movie id: "+this.id);
		System.out.println("Movie language: "+this.language);
		System.out.println("Movie ticket price: "+this.ticket_price);
		System.out.println("Available Seats: "+this.available_seats);
	}
	
}
class BookingManager{
	Scanner sc  = new Scanner(System.in);
	ArrayList<Movie> movies = new ArrayList<>();
	ArrayList<Ticket> tickets = new ArrayList<>();
	int ticketCounter = 5001;
	
	public void addMovie() {
	    System.out.print("Enter MovieID: ");
	    String id = sc.nextLine();
	    
	    String checkSql = "SELECT COUNT(*) FROM Movies WHERE movie_Id = ?";
	    
	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
	        
	        checkStmt.setString(1, id);
	        try (ResultSet rs = checkStmt.executeQuery()) {
	            if (rs.next() && rs.getInt(1) > 0) {
	                System.out.println("❌ Error: Movie ID already exists in the database!");
	                return;
	            }
	        }
	        
	        System.out.println("Enter Movie name:");
	        String name = sc.nextLine();
	        
	        System.out.print("Enter Movie Language: ");
	        String language = sc.nextLine();
	        
	        System.out.println("Enter Ticket Price: ");
	        double ticket_price = Double.parseDouble(sc.nextLine());
	        
	        System.out.println("Enter Available Seats: ");
	        int available_seats = Integer.parseInt(sc.nextLine());
	        
	       
	        String insertSql = "INSERT INTO Movies (movie_Id, movie_name, movie_language, ticket_price, available_seats) VALUES (?, ?, ?, ?, ?)";
	        
	        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
	            insertStmt.setString(1, id);
	            insertStmt.setString(2, name);
	            insertStmt.setString(3, language);
	            insertStmt.setDouble(4, ticket_price);
	            insertStmt.setInt(5, available_seats);
	            
	            int rowsInserted = insertStmt.executeUpdate();
	            if (rowsInserted > 0) {
	                System.out.println("✅ Movie added to Database successfully!");
	            }
	        }
	        
	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Add Movie: " + e.getMessage());
	    }
	}

	public void view_Movies() {
	    String sql = "SELECT * FROM Movies";
	    boolean hasMovies = false;

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {

	        System.out.println("\n========= ALL MOVIES IN DATABASE =========");
	        while (rs.next()) {
	            hasMovies = true;
	            String id = rs.getString("movie_Id");
	            String name = rs.getString("movie_name");
	            String language = rs.getString("movie_language");
	            double price = rs.getDouble("ticket_price");
	            int seats = rs.getInt("available_seats");

	            System.out.println("Movie ID: " + id + " | Name: " + name + 
	                               " | Language: " + language + " | Price: Rs." + price + 
	                               " | Available Seats: " + seats);
	            System.out.println("------------------------------------------");
	        }

	        if (!hasMovies) {
	            System.out.println("No Movies found in the database!");
	        }

	    } catch (Exception e) {
	        System.out.println("❌ Database Error during View Movies: " + e.getMessage());
	    }
	}

	public void searchMovieById() {
	    System.out.println("Enter Movie ID to search: ");
	    String id = sc.nextLine();
	    String sql = "SELECT * FROM Movies WHERE movie_Id = ?";
	    
	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, id);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                System.out.println("Movie Found!");
	                System.out.println("Movie ID: " + rs.getString("movie_Id") + 
	                                   " | Name: " + rs.getString("movie_name") + 
	                                   " | Language: " + rs.getString("movie_language") + 
	                                   " | Price: Rs." + rs.getDouble("ticket_price") + 
	                                   " | Available Seats: " + rs.getInt("available_seats"));
	            } else {
	                System.out.println("Movie Not Found!");
	            }
	        }
	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Search by ID: " + e.getMessage());
	    }
	}

	public void searchMovieByName() {
	    System.out.println("Enter Movie Name To Search: ");
	    String name = sc.nextLine();
	    
	    String sql = "SELECT * FROM Movies WHERE movie_name LIKE ?";
	    
	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, "%" + name + "%");
	        try (ResultSet rs = stmt.executeQuery()) {
	            boolean found = false;
	            while (rs.next()) {
	                found = true;
	                System.out.println("Movie Found!");
	                System.out.println("Movie ID: " + rs.getString("movie_Id") + 
	                                   " | Name: " + rs.getString("movie_name") + 
	                                   " | Language: " + rs.getString("movie_language") + 
	                                   " | Price: Rs." + rs.getDouble("ticket_price") + 
	                                   " | Available Seats: " + rs.getInt("available_seats"));
	            }
	            if (!found) System.out.println("Movie Not Found!");
	        }
	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Search by Name: " + e.getMessage());
	    }
	}

	public void displayAvailableMovies() {
	    String sql = "SELECT * FROM Movies WHERE available_seats > 0";
	    
	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {
	        
	        boolean found = false;
	        while (rs.next()) {
	            found = true;
	            System.out.println("Movie ID: " + rs.getString("movie_Id") + 
	                               " | Name: " + rs.getString("movie_name") + 
	                               " | Price: Rs." + rs.getDouble("ticket_price") + 
	                               " | Available Seats: " + rs.getInt("available_seats"));
	        }
	        if (!found) System.out.println("No Movies Available");
	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Display Available: " + e.getMessage());
	    }
	}

	public void sortMoviesByTicketPrice() {
	    
	    String sql = "SELECT * FROM Movies ORDER BY ticket_price ASC";
	    
	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {
	        
	        System.out.println("Movies Sorted By Ticket Price:");
	        while (rs.next()) {
	            System.out.println("Movie Name: " + rs.getString("movie_name") + 
	                               " | Ticket Price: Rs." + rs.getDouble("ticket_price"));
	        }
	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Sort: " + e.getMessage());
	    }
	}

	public void generate_Report() {
	    String movieCountSql = "SELECT COUNT(*) FROM Movies";
	    String ticketSql = "SELECT SUM(seat_Count), SUM(total_amount) FROM Tickets";

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt1 = conn.prepareStatement(movieCountSql);
	         ResultSet rs1 = stmt1.executeQuery();
	         PreparedStatement stmt2 = conn.prepareStatement(ticketSql);
	         ResultSet rs2 = stmt2.executeQuery()) {

	        int totalMovies = 0;
	        int totalTicketsBooked = 0;
	        double totalRevenue = 0.0;

	        if (rs1.next()) {
	            totalMovies = rs1.getInt(1);
	        }
	        if (rs2.next()) {
	            totalTicketsBooked = rs2.getInt(1);
	            totalRevenue = rs2.getDouble(2);
	        }

	        System.out.println("\n========== SYSTEM REPORT (FROM DATABASE) ==========");
	        System.out.println("Total Movies Available : " + totalMovies);
	        System.out.println("Total Tickets Booked   : " + totalTicketsBooked);
	        System.out.println("Total Revenue Generated: Rs. " + totalRevenue);
	        System.out.println("====================================================");

	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Report Generation: " + e.getMessage());
	    }
	}
 
	public void book_Ticket() {
	    System.out.println("Enter Customer ID : ");
	    String customer_ID = sc.nextLine();
	    
	    System.out.println("Enter Customer Name :");
	    String Name = sc.nextLine();
	    
	    System.out.println("Enter Movie ID : ");
	    String movie_ID = sc.nextLine();
	    
	    System.out.println("Enter Number Of Seats : ");
	    int seats = Integer.parseInt(sc.nextLine());

	    Connection conn = null;
	    try {
	        conn = DBConnection.getConnection();
	        conn.setAutoCommit(false); 

	        
	        String custCheckSql = "SELECT COUNT(*) FROM Customers WHERE customer_Id = ?";
	        try (PreparedStatement custCheckStmt = conn.prepareStatement(custCheckSql)) {
	            custCheckStmt.setString(1, customer_ID);
	            try (ResultSet rs = custCheckStmt.executeQuery()) {
	                if (rs.next() && rs.getInt(1) == 0) {
	                    String custInsertSql = "INSERT INTO Customers (customer_Id, customer_Name) VALUES (?, ?)";
	                    try (PreparedStatement custInsertStmt = conn.prepareStatement(custInsertSql)) {
	                        custInsertStmt.setString(1, customer_ID);
	                        custInsertStmt.setString(2, Name);
	                        custInsertStmt.executeUpdate();
	                    }
	                }
	            }
	        }

	        
	        String movieCheckSql = "SELECT ticket_price, available_seats, movie_name FROM Movies WHERE movie_Id = ?";
	        double ticketPrice = 0;
	        int availableSeats = 0;
	        String movieName = "";
	        
	        try (PreparedStatement movieCheckStmt = conn.prepareStatement(movieCheckSql)) {
	            movieCheckStmt.setString(1, movie_ID);
	            try (ResultSet rs = movieCheckStmt.executeQuery()) {
	                if (!rs.next()) {
	                    System.out.println("❌ Error: Movie Not Found!");
	                    conn.rollback();
	                    return;
	                }
	                ticketPrice = rs.getDouble("ticket_price");
	                availableSeats = rs.getInt("available_seats");
	                movieName = rs.getString("movie_name");
	            }
	        }

	        if (seats <= 0 || seats > availableSeats) {
	            System.out.println("❌ Error: Not Enough Seats Available! Left: " + availableSeats);
	            conn.rollback();
	            return;
	        }

	        
	        String updateMovieSql = "UPDATE Movies SET available_seats = available_seats - ? WHERE movie_Id = ?";
	        try (PreparedStatement updateMovieStmt = conn.prepareStatement(updateMovieSql)) {
	            updateMovieStmt.setInt(1, seats);
	            updateMovieStmt.setString(2, movie_ID);
	            updateMovieStmt.executeUpdate();
	        }

	        
	        double totalAmount = ticketPrice * seats;
	        int nextTicketId = ticketCounter++;

	        String insertTicketSql = "INSERT INTO Tickets (ticket_Id, customer_Id, movie_id, seat_Count, total_amount) VALUES (?, ?, ?, ?, ?)";
	        try (PreparedStatement insertTicketStmt = conn.prepareStatement(insertTicketSql)) {
	            insertTicketStmt.setInt(1, nextTicketId);
	            insertTicketStmt.setString(2, customer_ID);
	            insertTicketStmt.setString(3, movie_ID);
	            insertTicketStmt.setInt(4, seats);
	            insertTicketStmt.setDouble(5, totalAmount);
	            insertTicketStmt.executeUpdate();
	        }

	        conn.commit(); 
	        System.out.println("✅ Ticket Booked Successfully!");
	        System.out.println("Ticket ID    : " + nextTicketId);
	        System.out.println("Movie Name   : " + movieName);
	        System.out.println("Seats Booked : " + seats);
	        System.out.println("Total Amount : Rs. " + totalAmount);

	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Booking: " + e.getMessage());
	        if (conn != null) {
	            try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
	        }
	    } finally {
	        if (conn != null) {
	            try { conn.close(); } catch (Exception e) { e.printStackTrace(); }
	        }
	    }
	}

	public void viewTickets() {
	    
	    String sql = "SELECT t.ticket_Id, c.customer_Name, m.movie_name, t.seat_Count, t.total_amount " +
	                 "FROM Tickets t " +
	                 "INNER JOIN Customers c ON t.customer_Id = c.customer_Id " +
	                 "INNER JOIN Movies m ON t.movie_id = m.movie_Id";
	    
	    boolean hasTickets = false;

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {

	        System.out.println("\n========= ALL BOOKED TICKETS =========");
	        while (rs.next()) {
	            hasTickets = true;
	            System.out.println("Ticket ID    : " + rs.getInt("ticket_Id"));
	            System.out.println("Customer Name: " + rs.getString("customer_Name"));
	            System.out.println("Movie Name   : " + rs.getString("movie_name"));
	            System.out.println("Seats Booked : " + rs.getInt("seat_Count"));
	            System.out.println("Total Amount : Rs. " + rs.getDouble("total_amount"));
	            System.out.println("--------------------------------------");
	        }

	        if (!hasTickets) {
	            System.out.println("No Tickets found in the database!");
	        }

	    } catch (Exception e) {
	        System.out.println("❌ Database Error during View Tickets: " + e.getMessage());
	    }
	}

	public void cancelTicket() {
	    System.out.print("Enter Ticket ID to cancel: ");
	    int ticket_Id = Integer.parseInt(sc.nextLine());

	    Connection conn = null;
	    try {
	        conn = DBConnection.getConnection();
	        conn.setAutoCommit(false); 

	        
	        String findTicketSql = "SELECT movie_id, seat_Count FROM Tickets WHERE ticket_Id = ?";
	        String movie_id = null;
	        int seatCount = 0;

	        try (PreparedStatement findStmt = conn.prepareStatement(findTicketSql)) {
	            findStmt.setInt(1, ticket_Id);
	            try (ResultSet rs = findStmt.executeQuery()) {
	                if (!rs.next()) {
	                    System.out.println("❌ Error: Invalid Ticket ID or Ticket Not Found!");
	                    conn.rollback();
	                    return;
	                }
	                movie_id = rs.getString("movie_id");
	                seatCount = rs.getInt("seat_Count");
	            }
	        }

	        
	        String updateMovieSql = "UPDATE Movies SET available_seats = available_seats + ? WHERE movie_Id = ?";
	        try (PreparedStatement updateStmt = conn.prepareStatement(updateMovieSql)) {
	            updateStmt.setInt(1, seatCount);
	            updateStmt.setString(2, movie_id);
	            updateStmt.executeUpdate();
	        }

	        
	        String deleteTicketSql = "DELETE FROM Tickets WHERE ticket_Id = ?";
	        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteTicketSql)) {
	            deleteStmt.setInt(1, ticket_Id);
	            deleteStmt.executeUpdate();
	        }

	        
	        conn.commit();
	        System.out.println("✅ Ticket Cancelled Successfully!");
	        System.out.println(seatCount + " Seats returned to the movie.");

	    } catch (Exception e) {
	        System.out.println("❌ Database Error during Cancellation: " + e.getMessage());
	        if (conn != null) {
	            try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
	        }
	    } finally {
	        if (conn != null) {
	            try { conn.close(); } catch (Exception e) { e.printStackTrace(); }
	        }
	    }
	}

	
}

class Customer{
	private String customer_Id;
	private String customer_Name;
	
	Customer(String customer_Id,String customer_Name){
		
		this.customer_Id = customer_Id;
		this.customer_Name = customer_Name;
	}
	public String get_Customer_Id() {
		return this.customer_Id;
	}
	public String get_Customer_Name() {
		return this.customer_Name;
	}
	public void displayCustomer() {
		System.out.println("Customer ID :"+ this.customer_Id);
		System.out.println("Customer Name :"+ this.customer_Name);
	}	

}

class Ticket{
	private int ticketId;
	private Customer customer;
	private Movie movie;
	private int seatCount;
	private double totalAmount;
	
	Ticket(int ticketId , Customer customer ,Movie movie , int seatCount , double totalAmount){
		this.ticketId = ticketId;
		this.customer = customer;
		this.movie = movie;
		this.seatCount = seatCount;
		this.totalAmount = totalAmount;
	}
	public int get_Ticket_Id() {
		return this.ticketId;
	}
	public Customer get_Customer() {
		return customer;
	}
	public Movie get_Movie() {
		return movie;
	}
	public int get_SeatCount() {
		return this.seatCount;
	}
	public double get_TotalAmount() {
		return this.totalAmount;
	}
	public void displayTicket() {
		System.out.println("Ticket ID : "+ticketId);
		System.out.println("Customer name : "+customer.get_Customer_Name());
		System.out.println("Movie name : "+movie.get_Movie_name());
		System.out.println("Seats Booked : "+seatCount);
		System.out.println("Total Amount : "+totalAmount);
	}
}

public class Movie_Ticket_Booking_System {
	public static void main(String[] args) {
		Scanner sc = new Scanner (System.in);
		BookingManager bm = new BookingManager();
		int choice;
		
		do {
			 System.out.println("\n========= MOVIE TICKET BOOKING SYSTEM =========");
			 System.out.println("1.Add Movie");
			 System.out.println("2.View Movie");
			 System.out.println("3.Book Ticket");
			 System.out.println("4.View All Tickets");
			 System.out.println("5.Search Movie By ID");
			 System.out.println("6.Search Movie By Name");
			 System.out.println("7.Display Available Movies Only");
			 System.out.println("8.Sort Movies By Ticket Price");
			 System.out.println("9.Generate Report");
			 System.out.println("10.Cancel Ticket");
			 System.out.println("11.Exit");
			 System.out.println("Enter your choice (1-11): ");
			 
			 choice = sc.nextInt();
			 sc.nextLine();
			 
			 switch(choice) {
			 case 1:
				 bm.addMovie();
				 break;
			 case 2:
				 bm.view_Movies();
				 break;
			 case 3:
				 bm.book_Ticket();
				 break;
			 case 4:
				 bm.viewTickets();
				 break;
			 case 5:
				 bm.searchMovieById();
				 break;
			 case 6:
				 bm.searchMovieByName();
				 break;
			 case 7:
				 bm.displayAvailableMovies();
				 break;
			 case 8:
				 bm.sortMoviesByTicketPrice();
				 break;
			 case 9:
				 bm.generate_Report();
				 break;
			 case 10:
				 bm.cancelTicket();
				 break;
			 case 11:
				 System.out.println("Thank you for using the system!");
				 break;
			default:
				System.out.println("Invalid Choice! Try again.");
			 }
		}while(choice != 11);
		sc.close();
		
	}
}