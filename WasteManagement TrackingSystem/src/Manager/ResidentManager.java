package Manager;

import CoreClasses.Resident;
import Exceptions.PersonalException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.HashSet;
import java.util.Random;

public class ResidentManager {
    
    // Regular expression patterns for validation
    public static final Pattern pattern_for_name = Pattern.compile("^[A-Z][a-z]+(?:\\s[A-Z][a-z]+)*$");
    public static final Pattern pattern_for_surname = Pattern.compile("^[A-Z][a-zA-Z'-]*$");
    public static final Pattern pattern_for_contact = Pattern.compile("^0\\d{9}$");
    public static final Pattern pattern_for_address = Pattern.compile("^\\d+\\s+[A-Za-z\\s'-]+,\\s*[A-Za-z\\s'-]+,\\s*[A-Za-z\\s'-]+,\\s*\\d{4}$");
    public static final Pattern pattern_for_houseid = Pattern.compile("^\\d{9}$");
    public static final Pattern pattern_for_pin = Pattern.compile("^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>])[A-Za-z\\d!@#$%^&*(),.?\":{}|<>]{8,}$");
    
    // Sets to track used contacts and IDs for uniqueness validation
    public static Set<Integer> used_house_contacts = new HashSet<>();
    public static Set<Integer> used_house_ids = new HashSet<>();
    
    public ResidentManager() {
    }
    
    // This method validates the resident's name format
    public void ValidateName(String string) throws PersonalException {
        if (string == null || string.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = string.trim();
        Matcher matcher = pattern_for_name.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Name/s: Example--Victor or Victor Kabelo");
    }
    
    // This method validates the resident's surname format
    public void ValidateSurname(String string) throws PersonalException {
        if (string == null || string.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = string.trim();
        Matcher matcher = pattern_for_name.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Surname: Example--Makeke");
    }
    
    // This method checks if a contact number is unique (prevents duplicates)
    public boolean isUniqueContact(String contact) throws PersonalException {
        int convert = Integer.parseInt(contact);
        
        if (used_house_contacts.contains(convert))
            throw new PersonalException("Household Contact exists");
        
        used_house_contacts.add(convert);
        return true;
    }
    
    // This method removes a contact number from the tracking set (used when user cancels registration)
    public void remove_contact(String number) {
        int convert = Integer.parseInt(number);
        used_house_contacts.remove(convert);
    }
    
    // This method validates the contact number format (South African format starting with 0)
    public void validateHouse_Contact(String contact) throws PersonalException {
        if (contact == null || contact.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = contact.trim();
        Matcher matcher = pattern_for_contact.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Contact Number: Example--0121231234");
    }
    
    // This method validates the address format
    public void validateHouse_Address(String address) throws PersonalException {
        if (address == null || address.trim().isEmpty())
            throw new PersonalException("Selection cannot be empty");
        
        String trimmed = address.trim();
        Matcher matcher = pattern_for_address.matcher(trimmed);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Address: Example--123 Main Street, Sandton, Johannesburg, 2196");
    }
    
    // This method checks if a household ID is unique
    public boolean isUniqueID(int id) throws PersonalException {
        if (used_house_ids.contains(id))
            throw new PersonalException("Household ID exists");
        
        used_house_ids.add(id);
        return true;
    }
    
    // This method removes a household ID from the tracking set
    public void remove_id(int id) {
        used_house_ids.remove(id);
    }
    
    // This method validates that the household ID has exactly 9 digits
    public void validateHouse_id(int id) throws PersonalException {
        String numstr = String.valueOf(id);
        Matcher matcher = pattern_for_houseid.matcher(numstr);
        
        if (!matcher.matches())
            throw new PersonalException("Invalid Household ID (9 digits).");
    }
    
    // This method validates the resident's PIN with detailed error messages
    public void validateHouse_Pin(String pin) throws PersonalException {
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
        
        // Missing two elements (length ok)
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
        
        // Missing two elements with length issue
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
        
        // THREE ISSUES COMBINATIONS (missing three elements)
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
        
        // THREE ISSUES WITH LENGTH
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
        
        // Check for sequential/repetitive patterns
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
        
        String pin = "";
        pin = pin + upper.charAt(random.nextInt(upper.length()));
        pin = pin + lower.charAt(random.nextInt(lower.length()));
        pin = pin + numbers.charAt(random.nextInt(numbers.length()));
        pin = pin + special.charAt(random.nextInt(special.length()));
        
        for (int i = 4; i < 8; i++) {
            pin = pin + allChars.charAt(random.nextInt(allChars.length()));
        }
        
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