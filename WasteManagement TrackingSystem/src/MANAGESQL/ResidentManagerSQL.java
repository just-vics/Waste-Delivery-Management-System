package MANAGESQL;

import CoreClasses.Resident;
import java.sql.*;

import java.util.List;
import java.util.ArrayList;

public class ResidentManagerSQL {
    
    private static final String DB_url = "jdbc:mysql://localhost:3306/waste_management";
    private static final String DB_user = "root";
    private static final String DB_password = "P@ssword@2004";
    
    public ResidentManagerSQL() {
    }
    
    // This method inserts a new resident into the RESIDENTS table
    public void add_to_db(Resident resident) {
        String sql = "INSERT INTO RESIDENTS(NAME, SURNAME, CONTACT_NUMBER, ADDRESS, HOUSE_ID, PASSWORD) VALUES(?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
            p.setString(1, resident.getheadname());
            p.setString(2, resident.getheadsurname());
            p.setString(3, resident.getheadcontact());
            p.setString(4, resident.getheadaddress());
            p.setInt(5, resident.gethead_id());
            p.setString(6, resident.gethead_pin());
            
            int rowsaffected = p.executeUpdate();
            
            if (rowsaffected > 0)
                System.out.println("Resident added successfully");
            else
                System.out.println("Failed to add user");
            
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // This method tests the database connection
    public void TestConnection() {
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password)) {
            System.out.println("Connection Successful");
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
    }
    
    // This method checks if a household ID already exists in the database
    public boolean idexists(int id) {
        String sql = "SELECT * FROM RESIDENTS WHERE HOUSE_ID = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
            
            p.setInt(1, id);
            
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    return true;
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error checking ID: " + e.getMessage());
        }
        
        return false;
    }
    
    // This method retrieves a resident by their PIN for login authentication
    public Resident getResidentByPin(String pin) {
        String sql = "SELECT * FROM RESIDENTS WHERE PASSWORD = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, pin);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Resident(
                        rs.getString("NAME"),
                        rs.getString("SURNAME"),
                        rs.getString("CONTACT_NUMBER"),
                        rs.getString("ADDRESS"),
                        rs.getInt("HOUSE_ID"),
                        rs.getString("PASSWORD")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching resident by PIN: " + e.getMessage());
        }
        return null;
    }
    
    // This method gets the total number of households registered (used for admin reports)
    public int getTotalHouseholds() {
        String sql = "SELECT COUNT(*) as total FROM RESIDENTS";
        int total = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getInt("total");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting total households: " + e.getMessage());
        }
        
        return total;
    }
    
    // This method gets the full name of a household head by house ID
    public String getHouseholdName(int houseId) {
        String sql = "SELECT NAME, SURNAME FROM RESIDENTS WHERE HOUSE_ID = ?";
        String name = "";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, houseId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                name = rs.getString("NAME") + " " + rs.getString("SURNAME");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting household name: " + e.getMessage());
        }
        
        return name;
    }
    
    // This method returns all residents
    public List<Resident> getAllResidents() {
        List<Resident> residents = new ArrayList<>();
        String sql = "SELECT * FROM RESIDENTS ORDER BY HOUSE_ID";
    
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
        
        while (rs.next()) {
            Resident resident = new Resident(
                rs.getString("NAME"),
                rs.getString("SURNAME"),
                rs.getString("CONTACT_NUMBER"),
                rs.getString("ADDRESS"),
                rs.getInt("HOUSE_ID"),
                rs.getString("PASSWORD")
            );
                residents.add(resident);
            }
        
        } catch (SQLException e) {
            System.out.println("Error fetching residents: " + e.getMessage());
        }
    
        return residents;
   }
}