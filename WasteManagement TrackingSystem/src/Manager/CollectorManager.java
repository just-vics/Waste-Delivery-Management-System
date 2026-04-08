package Manager;

import CoreClasses.Collector;
import Exceptions.PersonalException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.HashSet;
import java.util.Random;

public class CollectorManager {
    
    // Regular expression patterns for validation
    public static final Pattern pattern_for_name = Pattern.compile("^[A-Z][a-z]+(?:\\s[A-Z][a-z]+)*$"); // Validates collector name (e.g., Victor or Victor Kabelo)
    public static final Pattern pattern_for_area = Pattern.compile("^[A-Z][a-z]+(?:\\s[A-Z][a-z]+)*$"); // Validates service area (e.g., Centurion)
    public static final Pattern pattern_for_collectorid = Pattern.compile("^\\d{10}$"); // Validates collector ID (must be exactly 10 digits)
    public static final Pattern pattern_for_pin = Pattern.compile("^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>])[A-Za-z\\d!@#$%^&*(),.?\":{}|<>]{8,}$"); // Validates PIN (uppercase, special char, min 8 chars)
    
    // Set to track used collector IDs (ensures uniqueness during signup)
    public static Set<Integer> used_house_ids = new HashSet<>();
    
    public CollectorManager() {
    }
    
    // This method validates the collector's name format
    public void ValidateName(String string) throws PersonalException {
        if (string == null || string.isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = string.trim();
        Matcher matcher = pattern_for_name.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Name/s: Example--Victor or Victor Kabelo");
    }
    
    // This method validates the collector's service area format
    public void validateService_Area(String address) throws PersonalException {
        if (address == null || address.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = address.trim();
        Matcher matcher = pattern_for_area.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Service Address: Example -- Centurion");
    }
    
    // This method checks if a collector ID is unique (prevents duplicate IDs)
    public boolean isUniqueID(int id) throws PersonalException {
        if (used_house_ids.contains(id))
            throw new PersonalException("Collector ID exists");
        
        used_house_ids.add(id);
        return true;
    }
    
    // This method removes a collector ID from the tracking set (used when user cancels registration)
    public void remove_id(int id) {
        for (int h : used_house_ids) {
            if (h == id) {
                used_house_ids.remove(id);
            }
        }
    }
    
    // This method validates that collector ID has exactly 10 digits
    public void validateCollector_ID(int id) throws PersonalException {
        String numstr = String.valueOf(id);
        Matcher matcher = pattern_for_collectorid.matcher(numstr);
        String id_length = String.valueOf(id);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Collector ID (10 digits). You have " + id_length.length() + " characters");
    }
    
    // This method validates collector PIN with detailed error messages for security requirements
    public void validateCollector_Pin(String pin) throws PersonalException {
        if (pin == null || pin.trim().isEmpty()) {
            throw new PersonalException("PIN cannot be empty");
        }
        
        String trimmed = pin.trim();
        
        // INDIVIDUAL CHECKS (single issues)
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short - must be at least 8 characters");
        }
        
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase letter");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing lowercase letter");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing number");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing special character (!@#$%^&* etc.)");
        }
        
        // TWO ISSUES COMBINATIONS (Length + missing one element)
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short (min 8 chars) and missing uppercase letter");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short (min 8 chars) and missing lowercase letter");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short (min 8 chars) and missing number");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short (min 8 chars) and missing special character");
        }
        
        // MISSING TWO ELEMENTS
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase and lowercase letters");
        }
        
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase letter and number");
        }
        
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase letter and special character");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing lowercase letter and number");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing lowercase letter and special character");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing number and special character");
        }
        
        // MISSING TWO ELEMENTS (with length issue)
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing uppercase and lowercase letters");
        }
        
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing uppercase letter and number");
        }
        
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing uppercase letter and special character");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing lowercase letter and number");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing lowercase letter and special character");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing number and special character");
        }
        
        // THREE ISSUES COMBINATIONS (all three missing)
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase, lowercase letters and number");
        }
        
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase, lowercase letters and special character");
        }
        
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing uppercase letter, number and special character");
        }
        
        if (trimmed.length() >= 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing lowercase letter, number and special character");
        }
        
        // THREE ISSUES (with length)
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing uppercase, lowercase letters and number");
        }
        
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing uppercase, lowercase letters and special character");
        }
        
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing uppercase letter, number and special character");
        }
        
        if (trimmed.length() < 8 && trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short, missing lowercase letter, number and special character");
        }
        
        // FOUR ISSUES (missing all but one)
        if (trimmed.length() >= 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN missing all required elements (uppercase, lowercase, number, and special character)");
        }
        
        // ALL FIVE ISSUES (including length)
        if (trimmed.length() < 8 && !trimmed.matches(".*[A-Z].*") && !trimmed.matches(".*[a-z].*") && !trimmed.matches(".*\\d.*") && !trimmed.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new PersonalException("PIN too short AND missing all required elements (uppercase, lowercase, number, and special character)");
        }
        
        // Check for invalid characters
        if (!trimmed.matches("[A-Za-z\\d!@#$%^&*(),.?\":{}|<>]+")) {
            String invalidChars = "";
            for (int i = 0; i < trimmed.length(); i++) {
                char c = trimmed.charAt(i);
                String charStr = String.valueOf(c);
                if (!charStr.matches("[A-Za-z\\d!@#$%^&*(),.?\":{}|<>]")) {
                    invalidChars = invalidChars + c + " ";
                }
            }
            throw new PersonalException("PIN contains invalid characters: '" + invalidChars.trim() + "' - use only letters, numbers, and !@#$%^&*(),.?\":{}|<>");
        }
        
        // Check for repetitive patterns (security check)
        if (trimmed.matches(".*(123|234|345|456|567|678|789|890).*")) {
            throw new PersonalException("PIN contains sequential numbers (123) - too easy to guess");
        }
        
        if (trimmed.matches(".*(abc|bcd|cde|def|efg|fgh|ghi|hij|ijk|jkl|klm|lmn|mno|nop|opq|pqr|qrs|rst|stu|tuv|uvw|vwx|wxy|xyz).*")) {
            throw new PersonalException("PIN contains sequential letters (abc) - too easy to guess");
        }
        
        if (trimmed.matches(".*(.)\\1{2,}.*")) {
            throw new PersonalException("PIN contains repeated characters (111) - too easy to guess");
        }
        
        // Final regex validation
        Matcher matcher = pattern_for_pin.matcher(trimmed);
        if (!matcher.matches()) {
            throw new PersonalException("PIN does not meet all security requirements");
        }
    }
    
    // This method generates a random secure PIN with uppercase, lowercase, number, and special character
    public String generatePin() {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String special = "!@#$%^&*";
        
        String allChars = upper + lower + numbers + special;
        Random random = new Random();
        
        // Ensure at least one of each required character type
        String pin = "";
        pin = pin + upper.charAt(random.nextInt(upper.length()));
        pin = pin + lower.charAt(random.nextInt(lower.length()));
        pin = pin + numbers.charAt(random.nextInt(numbers.length()));
        pin = pin + special.charAt(random.nextInt(special.length()));
        
        // Fill remaining characters to reach length 8
        for (int i = 4; i < 8; i++) {
            pin = pin + allChars.charAt(random.nextInt(allChars.length()));
        }
        
        // Shuffle characters to randomize order
        char[] pinArray = pin.toCharArray();
        for (int i = 0; i < pinArray.length; i++) {
            int randomIndex = random.nextInt(pinArray.length);
            char temp = pinArray[i];
            pinArray[i] = pinArray[randomIndex];
            pinArray[randomIndex] = temp;
        }
        
        return new String(pinArray);
    }
}