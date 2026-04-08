package wastemanagement.trackingsystem;

//import section
import Manager.ITEMANAGER;
import MANAGESQL.*;
import java.util.Scanner;
import java.util.InputMismatchException;
import Exceptions.PersonalException;
import CoreClasses.*;
import Manager.*;
import Interface.WasteCalculator;

public class WasteManagementTrackingSystem {
    
    private static Scanner input = new Scanner(System.in);
    private static Resident resident;
    private static Collector collector;
    private static ITEM item;
    private static ResidentManager manage_residents = new ResidentManager();
    private static ITEMANAGER manage_items = new ITEMANAGER();
    public static ResidentManagerSQL resident_sql = new ResidentManagerSQL();
    public static ITEMANAGERSQL item_sql = new ITEMANAGERSQL();
    public static CollectorManagerSQL collector_sql = new CollectorManagerSQL();
    private static WasteCalculatorManager calculator = new WasteCalculatorManager(resident_sql, collector_sql);
    
    public static void main(String[] args) {
        while (true) {
            Welcome_Menu();
            Resident_Menu();
            int resident_choice = Resident_Choice();
            Resident_or_Collector(resident_choice);
            if (resident_choice == 3)
                break;
        }
    }
    
    public static void Welcome_Menu() {
        System.out.println("Welcome Dear Resident");
        System.out.println();
    }
    
    public static void Resident_Menu() {
        System.out.println("1)Login \t 2)Sign Up \t 3)Leave");
    }
    
    public static int Resident_Choice() {
        int choice = 0;
        boolean valid;
        do {
            valid = true;
            try {
                System.out.print(": ");
                choice = input.nextInt();
                input.nextLine();
            } catch (InputMismatchException ex) {
                System.out.println("Error: Please input numbers");
                Welcome_Menu();
                Resident_Menu();
                valid = false;
                input.next();
            }
        } while (!valid);
        return choice;
    }
    
    public static void Collector_Welcome_Menu() {
        System.out.println();
        System.out.println("Welcome Dear Collector");
    }
    
    public static void Collector_Menu() {
        System.out.println("1)Login \t 2)SignUp \t 3)Leave");
    }
    
    public static int Collector_Choice() {
        int choice = 0;
        boolean valid;
        do {
            valid = true;
            try {
                System.out.print(": ");
                choice = input.nextInt();
            } catch (InputMismatchException ex) {
                System.out.println("Error: Please input numbers");
                Collector_Welcome_Menu();
                Collector_Menu();
                valid = false;
                input.next();
            }
        } while (!valid);
        return choice;
    }
    
    public static int Collector_Welcome_Choice() {
        int choice = 0;
        boolean valid;
        do {
            valid = true;
            try {
                System.out.print(": ");
                choice = input.nextInt();
            } catch (InputMismatchException ex) {
                System.out.println("Error: Please input numbers");
                valid = false;
                input.next();
            }
        } while (!valid);
        return choice;
    }
    
    public static void Admin_Welcome_Menu() {
        System.out.println();
        System.out.println("Welcome Dear Admin");
    }
    
    public static void Admin_Menu() {
        System.out.println("1)View System Report");
        System.out.println("2)View All Submissions made");
        System.out.println("3)Check Collector Activity");
        System.out.println("4)View All Households");
        System.out.println("5)View All Collectors");
        System.out.println("6)Exit");
    }
    
    public static int Admim_Choice() {
        int choice = 0;
        boolean valid;
        do {
            valid = true;
            try {
                System.out.print(": ");
                choice = input.nextInt();
                input.nextLine();
            } catch (InputMismatchException ex) {
                System.out.println("Error: Please input numbers");
                valid = false;
                input.next();
            }
        } while (!valid);
        return choice;
    }
    
    public static void Password_Menu() {
        System.out.println("1)Create Password \t 2)Let System create it for you \t 3)Return to Main Menu");
    }
    
    public static int Password_Choice() {
        int choice = 0;
        boolean valid;
        do {
            valid = true;
            try {
                System.out.print(": ");
                choice = input.nextInt();
            } catch (InputMismatchException ex) {
                System.out.println("Error: Please input numbers");
                Password_Menu();
                valid = false;
                input.next();
            }
        } while (!valid);
        return choice;
    }
    
    public static void Resident_Menu_Switch(int choice) {
        switch (choice) {
            case 1:
                int householdid = 0;
                int count = 4;
                String password = "";
                boolean exit = false;
                Resident validresident = null;
                System.out.println("Welcome to the Login Page");
                System.out.println("Press -1 to leave ");
                do {
                    System.out.print("Enter your House ID:");
                    householdid = input.nextInt();
                    input.nextLine();
                    if (householdid == -1) {
                        System.out.println("Returning to main menu");
                        return;
                    }
                    if (count == 1) {
                        System.out.printf("Returning to main menu");
                        System.out.println();
                        return;
                    }
                    if (!resident_sql.idexists(householdid)) {
                        count--;
                        System.out.printf("House ID not found! Attempts Left->{%d} ", count);
                        System.out.println();
                    } else {
                        break;
                    }
                } while (count > 0);
                System.out.print("Enter your password:");
                for (int i = 0; i < 5; i++) {
                    System.out.print("Attempts Left->{" + (5 - i) + "}:");
                    password = input.nextLine();
                    if (password.equals("-1")) {
                        System.out.println("Returning to main menu");
                        return;
                    }
                    validresident = resident_sql.getResidentByPin(password);
                    if (validresident != null && validresident.gethead_id() == householdid) {
                        System.out.println("Welcome " + validresident.getheadname() + " " + validresident.getheadsurname());
                        break;
                    }
                    if (i == 4) {
                        System.out.println("Too many failed attempts. Returning to main menu");
                        return;
                    }
                }
                if (validresident == null) {
                    break;
                }
                while (true) {
                    Resident_Select_Menu();
                    int resident_choice = Resident_Choice();
                    if (resident_choice == 3) {
                        break;
                    }
                    Resident_Select_Menu_Switch(resident_choice, validresident.gethead_id());
                }
                break;
            case 2:
                boolean valid;
                String headName = "";
                String headsurname = "";
                String headnumber = "";
                String headaddress = "";
                int householdId = 0;
                String pin = "";
                System.out.println("Press -1 to leave ");
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Name/s: ");
                        headName = input.nextLine();
                        if (headName.equals("-1")) {
                            break;
                        }
                        manage_residents.ValidateName(headName);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    }
                } while (!valid);
                if (headName.equals("-1")) {
                    break;
                }
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Suranme: ");
                        headsurname = input.nextLine();
                        if (headsurname.equals("-1")) {
                            break;
                        }
                        manage_residents.ValidateSurname(headsurname);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    }
                } while (!valid);
                if (headsurname.equals("-1"))
                    break;
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Contact Number: ");
                        headnumber = input.nextLine();
                        if (headnumber.equals("-1"))
                            break;
                        manage_residents.isUniqueContact(headnumber);
                        manage_residents.validateHouse_Contact(headnumber);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    }
                } while (!valid);
                if (headnumber.equals("-1")) {
                    manage_residents.remove_contact(headnumber);
                    break;
                }
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Address: ");
                        headaddress = input.nextLine();
                        if (headaddress.equals("-1"))
                            break;
                        manage_residents.validateHouse_Address(headaddress);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    }
                } while (!valid);
                if (headaddress.equals("-1")) {
                    manage_residents.remove_contact(headnumber);
                    break;
                }
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Household ID{9}: ");
                        householdId = input.nextInt();
                        input.nextLine();
                        if (householdId == -1)
                            break;
                        manage_residents.isUniqueID(householdId);
                        manage_residents.validateHouse_id(householdId);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    } catch (InputMismatchException e) {
                        System.out.println("ERROR: Please enter numbers only.");
                        valid = false;
                        input.nextLine();
                    }
                } while (!valid);
                if (householdId == -1) {
                    manage_residents.remove_contact(headnumber);
                    manage_residents.remove_id(householdId);
                    break;
                }
                int password_choice = 0;
                do {
                    valid = true;
                    Password_Menu();
                    try {
                        password_choice = Password_Choice();
                        switch (password_choice) {
                            case 1:
                                System.out.print("Create your pin numbers(press -1 to go back to Password Menu): ");
                                pin = input.next();
                                if (pin.equals("-1")) {
                                    manage_residents.remove_contact(headnumber);
                                    manage_residents.remove_id(householdId);
                                    System.out.println("Returning to Password Menu...\n");
                                    valid = false;
                                    break;
                                }
                                input.nextLine();
                                manage_residents.validateHouse_Pin(pin);
                                System.out.println("PIN validated successfully!");
                                break;
                            case 2:
                                pin = manage_residents.generatePin();
                                System.out.println("Your system-generated PIN is: " + pin);
                                manage_residents.validateHouse_Pin(pin);
                                System.out.println("PIN validated successfully! Don't forget it!");
                                break;
                            case 3:
                                manage_residents.remove_contact(headnumber);
                                manage_residents.remove_id(householdId);
                                System.out.println("Returning to Welcome Menu...");
                                return;
                            default:
                                System.out.println("Invalid Selection (1-3)");
                                valid = false;
                        }
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        System.out.println("Please try again.\n");
                        valid = false;
                    } catch (InputMismatchException ex) {
                        System.out.println("ERROR: Please enter numbers only");
                        valid = false;
                        input.next();
                    }
                } while (!valid);
                resident = new Resident(headName, headsurname, headnumber, headaddress, householdId, pin);
                resident_sql.add_to_db(resident);
                break;
            case 3:
                System.out.println("Termination");
                return;
            default:
                System.out.println("Invalid Selection 1-3");
                break;
        }
    }
    
    public static void Collector_Menu_Switch(int choice) {
        CollectorManager managecollector = new CollectorManager();
        CollectorManagerSQL collector_sql = new CollectorManagerSQL();
        switch (choice) {
            case 1:
                int collectorid = 0;
                int count = 4;
                String password = "";
                boolean exit = false;
                Collector validcollector = null;
                System.out.println();
                System.out.println("Welcome to the Login Page");
                System.out.println("Press -1 to leave ");
                do {
                    System.out.print("Enter your Collector ID:");
                    collectorid = input.nextInt();
                    input.nextLine();
                    if (collectorid == -1) {
                        System.out.println("Returning to main menu");
                        return;
                    }
                    if (count == 1) {
                        System.out.printf("Returning to main menu");
                        System.out.println();
                        return;
                    }
                    if (!collector_sql.idexists(collectorid)) {
                        count--;
                        System.out.printf("Collector ID not found! Attempts Left->{%d} ", count);
                        System.out.println();
                    } else {
                        break;
                    }
                } while (count > 0);
                System.out.print("Enter your password:");
                for (int i = 0; i < 5; i++) {
                    System.out.print("Attempts Left->{" + (5 - i) + "}:");
                    password = input.nextLine();
                    if (password.equals("-1")) {
                        System.out.println("Returning to main menu");
                        return;
                    }
                    validcollector = collector_sql.getResidentByPin(password);
                    if (validcollector != null && validcollector.get_collector_ID() == collectorid) {
                        System.out.println();
                        System.out.println("Welcome " + validcollector.get_collector_name().toUpperCase());
                        break;
                    }
                    if (i == 4) {
                        System.out.println("Too many failed attempts. Returning to main menu");
                        return;
                    }
                }
                if (validcollector == null) {
                    break;
                }
                while (true) {
                    Collector_Select_Menu();
                    int collector_choice = Collector_Welcome_Choice();
                    System.out.println();
                    if (collector_choice == 2) {
                        break;
                    }
                    Collector_Select_Menu_Switch(collector_choice, validcollector.get_collector_ID());
                }
                break;
            case 2:
                System.out.println();
                int collectorId = 0;
                String collectorName = "";
                String service_area = "";
                boolean valid;
                String pin = "";
                System.out.println("Welcome to the Signup Page");
                System.out.println("Press -1 to leave ");
                input.nextLine();
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Your Name: ");
                        collectorName = input.nextLine().trim();
                        if (collectorName.equals("-1")) {
                            break;
                        }
                        managecollector.ValidateName(collectorName);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    }
                } while (!valid);
                if (collectorName.equals("-1")) {
                    break;
                }
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Service Area: ");
                        service_area = input.nextLine();
                        if (service_area.equals("-1")) {
                            break;
                        }
                        managecollector.validateService_Area(service_area);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    }
                } while (!valid);
                if (service_area.equals("-1")) {
                    break;
                }
                do {
                    valid = true;
                    try {
                        System.out.print("Enter Collector ID{10}: ");
                        collectorId = input.nextInt();
                        input.nextLine();
                        if (collectorId == -1) {
                            break;
                        }
                        managecollector.isUniqueID(collectorId);
                        managecollector.validateCollector_ID(collectorId);
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        valid = false;
                    } catch (InputMismatchException e) {
                        System.out.println("ERROR: Please enter numbers.");
                        valid = false;
                        input.nextLine();
                    }
                } while (!valid);
                if (collectorId == -1) {
                    managecollector.remove_id(collectorId);
                    break;
                }
                int password_choice = 0;
                do {
                    valid = true;
                    Password_Menu();
                    try {
                        password_choice = Password_Choice();
                        switch (password_choice) {
                            case 1:
                                System.out.print("Create your pin numbers(press -1 to go back to Password Menu): ");
                                pin = input.next();
                                if (pin.equals("-1")) {
                                    managecollector.remove_id(collectorId);
                                    System.out.println("Returning to Password Menu...\n");
                                    valid = false;
                                    break;
                                }
                                input.nextLine();
                                managecollector.validateCollector_Pin(pin);
                                System.out.println("PIN validated successfully!");
                                break;
                            case 2:
                                pin = managecollector.generatePin();
                                System.out.println("Your system-generated PIN is: " + pin);
                                managecollector.validateCollector_Pin(pin);
                                System.out.println("PIN validated successfully! Don't forget it!");
                                break;
                            case 3:
                                managecollector.remove_id(collectorId);
                                System.out.println("Returning to Welcome Menu...");
                                return;
                            default:
                                System.out.println("Invalid Selection (1-3)");
                                break;
                        }
                    } catch (PersonalException ex) {
                        System.out.println("ERROR: " + ex.getMessage());
                        System.out.println("Please try again.\n");
                        valid = false;
                    } catch (InputMismatchException ex) {
                        System.out.println("ERROR: Please enter numbers only");
                        valid = false;
                        input.next();
                    }
                } while (!valid);
                collector = new Collector(collectorName, service_area, collectorId, pin);
                collector_sql.add_to_db(collector);
                break;
            case 3:
                System.out.println("Returning to Welcome Menu...");
                return;
            default:
                System.out.println("Invalid Selection 1-3");
                break;
        }
    }
    
    public static void Admin_Switch_Menu(int choice) {
        switch (choice) {
            case 1:
                System.out.println();
                System.out.println("SYSTEM REPORT");
                System.out.println();
                System.out.println("REGISTRATION STATISTICS");
                System.out.println("Total number of Households: " + resident_sql.getTotalHouseholds());
                System.out.println("Total number of Collectors: " + collector_sql.getTotalCollectors());
                System.out.println();
                System.out.println("WASTE STATISTICS");
                double plasticWeight = item_sql.getTotalPlasticWeight();
                double organicWeight = item_sql.getTotalOrganicWeight();
                double hazardousWeight = item_sql.getTotalHazardousWeight();
                double totalWeight = item_sql.getTotalOverallWeight();
                System.out.printf("PLASTIC: %.2f kg%n", plasticWeight);
                System.out.printf("ORGANIC: %.2f kg%n", organicWeight);
                System.out.printf("HAZARDOUS: %.2f kg%n", hazardousWeight);
                System.out.println("------------------------");
                System.out.printf("TOTAL: %.2f kg%n", totalWeight);
                System.out.println();
                System.out.println("COLLECTION STATUS");
                int uncollected = item_sql.getTotalUncollectedItems();
                int collected = item_sql.getTotalCollectedItems();
                int totalItems = uncollected + collected;
                System.out.println("Pending collections: " + uncollected);
                System.out.println("Completed collections: " + collected);
                if (totalItems > 0) {
                    double completionRate = (double) collected / totalItems * 100;
                    System.out.printf("Completion rate: %.1f%%%n", completionRate);
                }
                System.out.println();
                System.out.println("==============================");
                System.out.println();
                break;
            case 2:
                System.out.println();
                calculator.displayAllSubmissions();
                break;
            case 3:
                System.out.println();
                calculator.displayCollectorActivity();
                break;
            case 4:  
                System.out.println();
                calculator.displayAllHouseholds();
                break;
            
            case 5:  
                System.out.println();
                calculator.displayAllCollectors();
                break;
            
            case 6:  
                System.out.println("Returning to main menu...");
                return;
            
            default:
                System.out.println("Invalid Selection 1-6");
                break;
        }
    }
    
    public static void Resident_or_Collector(int choice) {
        final int COLLECTOR_SECRET_CODE = 2004;
        final int Admin_SECRET_CODE = 4118;
        if (choice == COLLECTOR_SECRET_CODE) {
            while (true) {
                Collector_Welcome_Menu();
                Collector_Menu();
                int collector_choice = Collector_Choice();
                Collector_Menu_Switch(collector_choice);
                if (collector_choice == 3)
                    break;
            }
        } else if (choice == Admin_SECRET_CODE) {
            while (true) {
                Admin_Welcome_Menu();
                Admin_Menu();
                int admin_choice = Admim_Choice();
                Admin_Switch_Menu(admin_choice);
                if (admin_choice == 6)
                    break;
            }
        } else {
            Resident_Menu_Switch(choice);
        }
    }
    
    public static void Resident_Select_Menu() {
        System.out.println("1)Submit waste entries");
        System.out.println("2)View all waste submissions");
        System.out.println("3)Return to Menu");
    }
    
    public static void Resident_Select_Menu_Switch(int choice, int loggedInHouseId) {
        int house_id = loggedInHouseId;
        switch (choice) {
            case 1:
                System.out.println();
                String itemname = "";
                String wastetype = "";
                double weight = 0;
                boolean valid;
                System.out.println("Welcome to the waste entry :");
                System.out.println("Note: press -1 to leave");
                while (true) {
                    do {
                        valid = true;
                        try {
                            System.out.print("Enter Waste Item Name:");
                            itemname = input.nextLine();
                            if (itemname.equals("-1")) {
                                break;
                            }
                            manage_items.ValidateWasteName(itemname);
                        } catch (PersonalException ex) {
                            System.out.println("ERROR: " + ex.getMessage());
                            valid = false;
                        }
                    } while (!valid);
                    if (itemname.equals("-1")) {
                        break;
                    }
                    do {
                        valid = true;
                        try {
                            System.out.print("Enter Waste type(Plastic/Organic/Hazardous):");
                            wastetype = input.nextLine();
                            if (wastetype.equals("-1")) {
                                break;
                            }
                            manage_items.WasteType(wastetype);
                        } catch (PersonalException ex) {
                            System.out.println("ERROR: " + ex.getMessage());
                            valid = false;
                        }
                    } while (!valid);
                    if (wastetype.equals("-1")) {
                        break;
                    }
                    do {
                        valid = true;
                        try {
                            System.out.print("Enter Weight in kg:");
                            weight = input.nextDouble();
                            input.nextLine();
                            if (weight == -1) {
                                break;
                            }
                            if (weight <= 0) {
                                System.out.println("ERROR: Weight must be greater than 0.");
                                valid = false;
                            } else if (weight >= 1000) {
                                System.out.println("That's " + (weight / 1000) + " tons!");
                            }
                        } catch (InputMismatchException e) {
                            System.out.println("ERROR: Please enter numbers.");
                            valid = false;
                            input.nextLine();
                        }
                    } while (!valid);
                    if (weight == -1) {
                        break;
                    }
                    item = new ITEM(house_id, itemname, wastetype, weight);
                    item_sql.add_to_db(item);
                    calculator.addItem(item);
                    System.out.print("Add another item? (y/n): ");
                    String another = input.nextLine();
                    if (another.equalsIgnoreCase("n")) {
                        break;
                    }
                }
                System.out.println();
                break;
            case 2:
                System.out.println("WASTE ENTRIES");
                System.out.println();
                calculator.displayWasteSummary(house_id);
                System.out.println();
                break;
            case 3:
                System.out.println("Returning to Menu...");
                return;
            default:
                System.out.println("Invalid Selection 1-3");
                break;
        }
    }
    
    public static void Collector_Select_Menu() {
        System.out.println("1)Collect submission");
        System.out.println("2)Return to Menu");
    }
    
    public static void Collector_Select_Menu_Switch(int choice, int loggedInHouseId) {
        int house_id = loggedInHouseId;
        switch (choice) {
            case 1:
                System.out.println("Welcome to the collect entry :");
                System.out.println("Note: press -1 to leave");
                calculator.displayAllUncollectedWaste();
                System.out.print("Select waste number to collect (or -1 to cancel): ");
                int selection = input.nextInt();
                input.nextLine();
                if (selection == -1) {
                    System.out.println("Returning to menu...");
                    return;
                }
                calculator.collectWaste(selection, house_id);
                break;
            case 2:
                System.out.println("Returning to Menu...");
                return;
            default:
                System.out.println("Invalid selection 1-2");
                break;
        }
    }
}