package Manager;

import CoreClasses.ITEM;
import Exceptions.PersonalException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ITEMANAGER {
    
    // Regular expression patterns for validation
    public static final Pattern pattern_for_string = Pattern.compile("^[A-Za-z]+$"); // Validates waste type (letters only)
    public static final Pattern pattern_for_wastename = Pattern.compile("^[a-zA-Z0-9]+(?:\\s[a-zA-Z0-9]+)*$"); // Validates waste name (letters, numbers, spaces)

    public ITEMANAGER() {
    }
    
    // This method validates the waste item name format (allows letters, numbers, and spaces)
    public void ValidateWasteName(String string) throws PersonalException {
        if (string == null || string.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = string.trim();
        Matcher matcher = pattern_for_wastename.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid letters only");
    }
    
    // This method validates the waste type entered by the user (must be Plastic, Organic, or Hazardous)
    public void WasteType(String itemtype) throws PersonalException {
        if (itemtype == null || itemtype.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = itemtype.trim();
        Matcher matcher = pattern_for_string.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid letters only");
        
        if (!itemtype.equalsIgnoreCase("Plastic") && !itemtype.equalsIgnoreCase("Organic") && !itemtype.equalsIgnoreCase("Hazardous")) {
            throw new PersonalException("Invalid Waste Type, please only (Plastic/Organic/Hazardous)");
        }
    }
}