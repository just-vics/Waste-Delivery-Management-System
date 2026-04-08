package MANAGESQL;

import CoreClasses.Collector;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class CollectorManagerSQL {
    
    
    private static final String DB_url = "jdbc:mysql://localhost:3306/waste_management";
    private static final String DB_user = "root";
    private static final String DB_password = "P@ssword@2004";
    
    public CollectorManagerSQL() {
    }
    
    // This method is used to insert collector info captured in Java into the SQL table COLLECTOR
    public void add_to_db(Collector collector) {
        String sql = "INSERT INTO COLLECTOR(NAME, AREA, COLLECTOR_ID, PASSWORD) VALUES(?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
            
            // Set the values from the Collector object into the prepared statement
            p.setString(1, collector.get_collector_name());
            p.setString(2, collector.get_collector_service_area());
            p.setInt(3, collector.get_collector_ID());
            p.setString(4, collector.get_collector_pin());
            
            int rowsaffected = p.executeUpdate();
            
            if (rowsaffected > 0)
                System.out.println("Collector added successfully");
            else
                System.out.println("Failed to add Collector");
            
        } catch (SQLException e) {
            System.out.println("Error:" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // This method tests if the database connection is working
    public void TestConnection() {
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password)) {
            System.out.println("Connection Successful");
        } catch (SQLException e) {
            System.out.println("Connection Failed:" + e.getMessage());
        }
    }
    
    // This method checks if a collector ID already exists in the database (used for login validation)
    public boolean idexists(int id) {
        String sql = "SELECT * FROM COLLECTOR WHERE COLLECTOR_ID = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
            
            p.setInt(1, id);
            
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    return true;   // ID exists
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error checking ID: " + e.getMessage());
        }
        
        return false;   // ID does not exist
    }
    
    // This method retrieves a collector from the database by their PIN (used for login authentication)
    public Collector getResidentByPin(String pin) {
        String sql = "SELECT * FROM COLLECTOR WHERE PASSWORD = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, pin);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Collector(
                        rs.getString("NAME"),
                        rs.getString("AREA"),
                        rs.getInt("COLLECTOR_ID"),
                        rs.getString("PASSWORD")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching resident by PIN: " + e.getMessage());
        }
        return null;   // No collector found with this PIN
    }
    
    // This method gets the total number of collectors in the database (used for admin reports)
    public int getTotalCollectors() {
        String sql = "SELECT COUNT(*) as total FROM COLLECTOR";
        int total = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getInt("total");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting total collectors: " + e.getMessage());
        }
        
        return total;
    }
    
    // This method retrieves all collectors from the database (used for admin collector activity report)
    public List<Collector> getAllCollectors() {
        List<Collector> collectors = new ArrayList<>();
        String sql = "SELECT * FROM COLLECTOR ORDER BY COLLECTOR_ID";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Collector collector = new Collector(
                    rs.getString("NAME"),
                    rs.getString("AREA"),
                    rs.getInt("COLLECTOR_ID"),
                    rs.getString("PASSWORD")
                );
                collectors.add(collector);
            }
            
        } catch (SQLException e) {
            System.out.println("Error fetching collectors: " + e.getMessage());
        }
        
        return collectors;
    }
    
}