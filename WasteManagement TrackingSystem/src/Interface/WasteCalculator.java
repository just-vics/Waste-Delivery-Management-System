package Interface;

import CoreClasses.ITEM;

public interface WasteCalculator {
    
    // Core calculation methods
    double calculateItemScore(ITEM item);
    double getHouseholdScore(int houseId);
    String getHouseholdWasteInfo(int houseId);
    String getWasteByType(int houseId, String wasteType);
    double getTotalWeightByType(String wasteType);
    
    // Display methods
    void displayWasteSummary(int loggedInHouseId);
    void displayAllSubmissions();
    void displayCollectorActivity();
    void displayAllHouseholds();
    void displayAllCollectors();
}