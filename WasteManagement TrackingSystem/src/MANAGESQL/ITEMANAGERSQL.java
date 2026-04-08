package MANAGESQL;

import CoreClasses.ITEM;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class ITEMANAGERSQL {
    
    private static final String DB_url = "jdbc:mysql://localhost:3306/waste_management";
    private static final String DB_user = "root";
    private static final String DB_password = "P@ssword@2004";
    
    public ITEMANAGERSQL() {
    }
    
    // This method inserts a waste item into the ITEMS table
    public void add_to_db(ITEM item) {
        String sql = "INSERT INTO ITEMS(HOUSE_ID, WASTE_NAME, WASTE_TYPE, WEIGHT, IS_COLLECTED) VALUES(?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
            p.setInt(1, item.get_house_id());
            p.setString(2, item.get_item_name());
            p.setString(3, item.get_waste_type());
            p.setDouble(4, item.get_weight());
            p.setBoolean(5, item.isCollected());
            
            int rowsaffected = p.executeUpdate();
            
            if (rowsaffected > 0)
                System.out.println("ITEM added successfully");
            else
                System.out.println("Failed to add ITEM");
            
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
    
    // This method retrieves all waste items for a specific household
    public List<ITEM> getItemsByHouseId(int houseId) {
        List<ITEM> items = new ArrayList<>();
        String sql = "SELECT * FROM ITEMS WHERE HOUSE_ID = ? ORDER BY ENTRY_DATE DESC";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, houseId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ITEM item = new ITEM(
                    rs.getInt("HOUSE_ID"),
                    rs.getString("WASTE_NAME"),
                    rs.getString("WASTE_TYPE"),
                    rs.getDouble("WEIGHT")
                );
                item.setCollected(rs.getBoolean("IS_COLLECTED"));
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.out.println("Error fetching items: " + e.getMessage());
        }
        
        return items;
    }
    
    // This method gets all uncollected waste items for collector view
    public List<ITEM> getAllUncollectedItems() {
        List<ITEM> items = new ArrayList<>();
        String sql = "SELECT * FROM ITEMS WHERE IS_COLLECTED = FALSE ORDER BY ENTRY_DATE DESC";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
            
            ResultSet rs = p.executeQuery();
            
            while (rs.next()) {
                ITEM item = new ITEM(
                    rs.getInt("HOUSE_ID"),
                    rs.getString("WASTE_NAME"),
                    rs.getString("WASTE_TYPE"),
                    rs.getDouble("WEIGHT")
                );
                item.setCollected(false);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.out.println("Error fetching uncollected items: " + e.getMessage());
        }
        
        return items;
    }
    
    // This method marks a waste item as collected and records which collector collected it
    public void markAsCollected(int houseId, String itemName, double weight, int collectorId) {
        String sql = "UPDATE ITEMS SET IS_COLLECTED = TRUE, COLLECTED_BY = ? WHERE HOUSE_ID = ? AND WASTE_NAME = ? AND WEIGHT = ? AND IS_COLLECTED = FALSE";
    
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement p = conn.prepareStatement(sql)) {
        
            p.setInt(1, collectorId);  // ← This is already correct
            p.setInt(2, houseId);
            p.setString(3, itemName);
            p.setDouble(4, weight);
        
            int rowsAffected = p.executeUpdate();
        
            if (rowsAffected > 0) {
                System.out.println("Waste item marked as collected by Collector ID: " + collectorId);
            } else {
                System.out.println("Failed to mark item as collected.");
            }
        
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
}
    
    // Helper method to get total weight by waste type
    public double getTotalWeightByType(String wasteType) {
        String sql = "SELECT SUM(WEIGHT) as total FROM ITEMS WHERE WASTE_TYPE = ?";
        double total = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, wasteType);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                total = rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting total weight for " + wasteType + ": " + e.getMessage());
        }
        
        return total;
    }
    
    // This method gets total weight of all plastic waste
    public double getTotalPlasticWeight() {
        return getTotalWeightByType("Plastic");
    }
    
    // This method gets total weight of all organic waste
    public double getTotalOrganicWeight() {
        return getTotalWeightByType("Organic");
    }
    
    // This method gets total weight of all hazardous waste
    public double getTotalHazardousWeight() {
        return getTotalWeightByType("Hazardous");
    }
    
    // This method gets total weight of all waste across all categories
    public double getTotalOverallWeight() {
        String sql = "SELECT SUM(WEIGHT) as total FROM ITEMS";
        double total = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting total weight: " + e.getMessage());
        }
        
        return total;
    }
    
    // This method gets count of uncollected waste items
    public int getTotalUncollectedItems() {
        String sql = "SELECT COUNT(*) as total FROM ITEMS WHERE IS_COLLECTED = FALSE";
        int total = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getInt("total");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting uncollected items: " + e.getMessage());
        }
        
        return total;
    }
    
    // This method gets count of collected waste items
    public int getTotalCollectedItems() {
        String sql = "SELECT COUNT(*) as total FROM ITEMS WHERE IS_COLLECTED = TRUE";
        int total = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getInt("total");
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting collected items: " + e.getMessage());
        }
        
        return total;
    }
    
    // This method gets all waste items with resident information (used for admin reports)
    public List<ITEM> getAllItemsWithResidentInfo() {
        List<ITEM> items = new ArrayList<>();
        String sql = "SELECT i.HOUSE_ID, i.WASTE_NAME, i.WASTE_TYPE, i.WEIGHT, i.IS_COLLECTED, " +
                     "r.NAME, r.SURNAME " +
                     "FROM ITEMS i " +
                     "JOIN RESIDENTS r ON i.HOUSE_ID = r.HOUSE_ID " +
                     "ORDER BY i.ENTRY_DATE DESC";
        
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                ITEM item = new ITEM(
                    rs.getInt("HOUSE_ID"),
                    rs.getString("WASTE_NAME"),
                    rs.getString("WASTE_TYPE"),
                    rs.getDouble("WEIGHT")
                );
                item.setCollected(rs.getBoolean("IS_COLLECTED"));
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.out.println("Error fetching all items: " + e.getMessage());
        }
        
        return items;
    }
    
    // This method gets all collected items with collector information (used for collector activity report)
    public List<ITEM> getItemsCollectedByCollector() {
        List<ITEM> items = new ArrayList<>();
        String sql = "SELECT i.HOUSE_ID, i.WASTE_NAME, i.WASTE_TYPE, i.WEIGHT, i.IS_COLLECTED, " +
                 "i.COLLECTED_BY, " +
                 "c.COLLECTOR_ID, c.NAME as COLLECTOR_NAME " +
                 "FROM ITEMS i " +
                 "LEFT JOIN COLLECTOR c ON i.COLLECTED_BY = c.COLLECTOR_ID " +
                 "WHERE i.IS_COLLECTED = TRUE " +
                 "ORDER BY c.COLLECTOR_ID, i.ENTRY_DATE DESC";
    
        try (Connection conn = DriverManager.getConnection(DB_url, DB_user, DB_password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
        
            while (rs.next()) {
                ITEM item = new ITEM(
                    rs.getInt("HOUSE_ID"),
                    rs.getString("WASTE_NAME"),
                    rs.getString("WASTE_TYPE"),
                    rs.getDouble("WEIGHT")
                );
                item.setCollected(true);
                item.setCollectedBy(rs.getInt("COLLECTED_BY"));  // ← ADD THIS LINE
                items.add(item);
            }
        
        } catch (SQLException e) {
            System.out.println("Error fetching collected items: " + e.getMessage());
        }
    
        return items;
    }
}