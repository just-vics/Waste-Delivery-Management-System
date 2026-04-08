package Manager;

import CoreClasses.*;
import Interface.WasteCalculator;
import MANAGESQL.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;

public class WasteCalculatorManager implements WasteCalculator {
    
    private List<ITEM> items;
    private ITEMANAGERSQL itemSQL;
    private ResidentManagerSQL resident_sql;
    private CollectorManagerSQL collector_sql;
    private Random random;
    
    // Constructor - initializes all required components
    public WasteCalculatorManager(ResidentManagerSQL resident_sql, CollectorManagerSQL collector_sql) {
        this.items = new ArrayList<>();
        this.itemSQL = new ITEMANAGERSQL();
        this.resident_sql = resident_sql;
        this.collector_sql = collector_sql;
        this.random = new Random();
    }
    
    // Alternative constructor for testing or specific use cases
    public WasteCalculatorManager(List<ITEM> items) {
        this.items = items;
        this.itemSQL = new ITEMANAGERSQL();
        this.random = new Random();
    }
    
    // This method adds an item to the in-memory list (used during current session)
    public void addItem(ITEM item) {
        items.add(item);
    }
    
    @Override
    public void displayWasteSummary(int loggedInHouseId) {
        List<ITEM> dbItems = itemSQL.getItemsByHouseId(loggedInHouseId);
        
        for (ITEM dbItem : dbItems) {
            boolean exists = false;
            for (ITEM existingItem : items) {
                if (existingItem.get_house_id() == dbItem.get_house_id() &&
                    existingItem.get_item_name().equals(dbItem.get_item_name()) &&
                    existingItem.get_weight() == dbItem.get_weight()) {
                    exists = true;
                    existingItem.setCollected(dbItem.isCollected());
                    break;
                }
            }
            if (!exists) {
                items.add(dbItem);
            }
        }
        
        boolean found = false;
        for (ITEM item : items) {
            if (item.get_house_id() == loggedInHouseId) {
                double score = calculateItemScore(item);
                String status = item.isCollected() ? "COLLECTED" : "PENDING";
                System.out.println("WASTE NAME: " + item.get_item_name().toUpperCase() + " TYPE: " + item.get_waste_type().toUpperCase() + " WEIGHT: " + String.format("%.2f", item.get_weight()) + " kg" + " Score: " + String.format("%.2f", score) + " GPS" + " Status: " + status);
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("No waste items submitted this session.");
        }
        System.out.println();
    }
    
    // This method displays all uncollected waste items for collectors (includes random distance)
    public void displayAllUncollectedWaste() {
        List<ITEM> uncollectedItems = itemSQL.getAllUncollectedItems();
        
        if (uncollectedItems.isEmpty()) {
            System.out.println("No pending waste items to collect.\n");
            return;
        }
        
        System.out.println("PENDING WASTE COLLECTIONS");
        
        int index = 1;
        for (ITEM item : uncollectedItems) {
            double kilometers = random.nextDouble();
            double score = calculateItemScore(item);
            System.out.println(index + ". House ID: " + item.get_house_id() + "   Waste: " + item.get_item_name().toUpperCase() + "   Type: " + item.get_waste_type().toUpperCase() + "   Weight: " + String.format("%.2f", item.get_weight()) + " kg" + "   GPS Score: " + String.format("%.2f", score) + " GSP" + "   Distance: " + String.format("%.2f", kilometers) + " km");
            System.out.println();
            index++;
        }
    }
    
    // This method marks a waste item as collected by a specific collector
    public void collectWaste(int selectionNumber, int collectorId) {
        List<ITEM> uncollectedItems = itemSQL.getAllUncollectedItems();
        
        if (selectionNumber < 1 || selectionNumber > uncollectedItems.size()) {
            System.out.println("Invalid selection!");
            return;
        }
        
        ITEM selectedItem = uncollectedItems.get(selectionNumber - 1);
        
        itemSQL.markAsCollected(selectedItem.get_house_id(),
                                selectedItem.get_item_name(),
                                selectedItem.get_weight(),
                                collectorId);
        
        for (ITEM item : items) {
            if (item.get_house_id() == selectedItem.get_house_id() &&
                item.get_item_name().equals(selectedItem.get_item_name()) &&
                Math.abs(item.get_weight() - selectedItem.get_weight()) < 0.001) {
                item.setCollected(true);
                break;
            }
        }
        
        selectedItem.setCollected(true);
        
        System.out.println("COLLECTION COMPLETE!");
        System.out.println("   House ID: " + selectedItem.get_house_id());
        System.out.println("   Waste: " + selectedItem.get_item_name().toUpperCase());
        System.out.println("   Type: " + selectedItem.get_waste_type().toUpperCase());
        System.out.println("   Weight: " + String.format("%.2f", selectedItem.get_weight()) + " kg");
        System.out.println("   Status: COLLECTED\n");
    }
    
    @Override
    public double calculateItemScore(ITEM item) {
        String wasteType = item.get_waste_type();
        double weight = item.get_weight();
        
        if (wasteType.equalsIgnoreCase("Plastic")) {
            return weight * 3.0;
        } else if (wasteType.equalsIgnoreCase("Organic")) {
            return weight * 0.5;
        } else if (wasteType.equalsIgnoreCase("Hazardous")) {
            return weight * 6.0;
        } else {
            return 0;
        }
    }
    
    @Override
    public double getHouseholdScore(int houseId) {
        double householdTotal = 0;
        for (ITEM item : items) {
            if (item.get_house_id() == houseId) {
                householdTotal += calculateItemScore(item);
            }
        }
        return householdTotal;
    }
    
    @Override
    public String getHouseholdWasteInfo(int houseId) {
        String message = "";
        for (ITEM item : items) {
            if (item != null && item.get_house_id() == houseId) {
                double score = calculateItemScore(item);
                message += item.get_waste_type() + ": " + item.get_item_name() + " (" + item.get_weight() + " kg) → Impact: " + String.format("%.2f", score) + " GSP\n";
            }
        }
        
        if (message.equals("")) {
            return "No waste items submitted yet.\n";
        }
        return message;
    }
    
    @Override
    public String getWasteByType(int houseId, String wasteType) {
        String message = "";
        for (ITEM item : items) {
            if (item.get_house_id() == houseId &&
                item.get_waste_type().equalsIgnoreCase(wasteType)) {
                double score = calculateItemScore(item);
                message += item.get_item_name() + ": " + String.format("%.2f", score) + " GSP ";
            }
        }
        
        if (message.equals("")) {
            return "No " + wasteType + " waste items submitted yet.";
        }
        return message;
    }
    
    @Override
    public double getTotalWeightByType(String wasteType) {
        double totalWeight = 0;
        for (ITEM item : items) {
            if (item.get_waste_type().equalsIgnoreCase(wasteType)) {
                totalWeight += item.get_weight();
            }
        }
        return totalWeight;
    }
    
    @Override
    public void displayAllSubmissions() {
        List<ITEM> allItems = itemSQL.getAllItemsWithResidentInfo();
        
        if (allItems.isEmpty()) {
            System.out.println("No waste submissions found.");
            return;
        }
        
        System.out.println("\n-----------------------------------------------------------------------");
        System.out.println("ALL WASTE SUBMISSIONS");
        System.out.println("-----------------------------------------------------------------------");
        
        int currentHouseId = -1;
        int itemCounter = 0;
        
        for (ITEM item : allItems) {
            if (currentHouseId != item.get_house_id()) {
                currentHouseId = item.get_house_id();
                String householdName = getHouseholdName(currentHouseId);
                itemCounter = 0;
                
                System.out.println("HOUSEHOLD ID: " + currentHouseId + " | " + householdName);
                System.out.println("---------------------------------------------------------");
            }
            
            double score = calculateItemScore(item);
            String status = item.isCollected() ? "COLLECTED" : "PENDING";
            itemCounter++;
            
            System.out.println("  " + itemCounter + ". " + item.get_item_name().toUpperCase());
            System.out.println("     Type: " + item.get_waste_type().toUpperCase());
            System.out.println("     Weight: " + String.format("%.2f", item.get_weight()) + " kg");
            System.out.println("     GPS Score: " + String.format("%.2f", score) + " GSP");
            System.out.println("     Status: " + status);
            System.out.println();
        }
        
        System.out.println("-----------------------------------------------------------------------");
    }
    
    // Helper method to get household name from resident_sql
    private String getHouseholdName(int houseId) {
        return resident_sql.getHouseholdName(houseId);
    }
    @Override    
    // This method displays all collectors and the waste items they have collected
    public void displayCollectorActivity() {
        List<Collector> allCollectors = collector_sql.getAllCollectors();
        List<ITEM> collectedItems = itemSQL.getItemsCollectedByCollector();
        
        if (allCollectors.isEmpty()) {
            System.out.println("No collectors registered yet.");
            return;
        }
        
        System.out.println("\n-----------------------------------------------------------------------");
        System.out.println("COLLECTOR ACTIVITY REPORT");
        System.out.println("-----------------------------------------------------------------------");
        
        for (Collector collector : allCollectors) {
            int collectorId = collector.get_collector_ID();
            String collectorName = collector.get_collector_name();
            
            List<ITEM> collectorItems = new ArrayList<>();
            for (ITEM item : collectedItems) {
                if (item.getCollectedBy() == collectorId) {
                    collectorItems.add(item);
                }
            }
            
            System.out.println("\n------------------------------------------------------------");
            System.out.println("Collector " + collectorId + ", " + collectorName);
            System.out.println("------------------------------------------------------------");
            
            if (collectorItems.isEmpty()) {
                System.out.println("  [None]");
            } else {
                Map<Integer, List<ITEM>> itemsByHouse = new HashMap<>();
                for (ITEM item : collectorItems) {
                    itemsByHouse.computeIfAbsent(item.get_house_id(), k -> new ArrayList<>()).add(item);
                }
                
                for (Map.Entry<Integer, List<ITEM>> entry : itemsByHouse.entrySet()) {
                    int houseId = entry.getKey();
                    List<ITEM> items = entry.getValue();
                    
                    System.out.print("  House ID " + houseId + " -- ");
                    for (int i = 0; i < items.size(); i++) {
                        ITEM item = items.get(i);
                        System.out.print(item.get_item_name() + "-" + item.get_waste_type());
                        if (i < items.size() - 1) {
                            System.out.print(", ");
                        }
                    }
                    System.out.println();
                }
            }
        }
        
        System.out.println("\n-----------------------------------------------------------------------");
    }
    @Override
    public void displayAllHouseholds() {
       List<Resident> allResidents = resident_sql.getAllResidents();
    
       if (allResidents.isEmpty()) {
           System.out.println("No households registered yet.");
           return;
        }
    
        System.out.println("\n-----------------------------------------------------------------------");
        System.out.println("ALL HOUSEHOLDS");
        System.out.println("-----------------------------------------------------------------------");
    
        int count = 1;
        for (Resident resident : allResidents) {
            System.out.println(count + ". HOUSEHOLD ID: " + resident.gethead_id());
            System.out.println("   Name: " + resident.getheadname() + " " + resident.getheadsurname());
            System.out.println("   Contact: " + resident.getheadcontact());
            System.out.println("   Address: " + resident.getheadaddress());
            System.out.println("---------------------------------------------------------");
            count++;
        }
    
        System.out.println("Total Households: " + (count - 1));
        System.out.println("-----------------------------------------------------------------------\n");
    }
    @Override
    public void displayAllCollectors() {
        List<Collector> allCollectors = collector_sql.getAllCollectors();
    
        if (allCollectors.isEmpty()) {
            System.out.println("No collectors registered yet.");
            return;
        }
    
        System.out.println("\n-----------------------------------------------------------------------");
        System.out.println("ALL COLLECTORS");
        System.out.println("-----------------------------------------------------------------------");
    
        int count = 1;
        for (Collector collector : allCollectors) {
            System.out.println(count + ". COLLECTOR ID: " + collector.get_collector_ID());
            System.out.println("   Name: " + collector.get_collector_name());
            System.out.println("   Service Area: " + collector.get_collector_service_area());
            System.out.println("---------------------------------------------------------");
            count++;
        }
    
        System.out.println("Total Collectors: " + (count - 1));
        System.out.println("-----------------------------------------------------------------------\n");
    }
}