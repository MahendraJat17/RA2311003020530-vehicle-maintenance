import java.util.Scanner;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Logging Middleware for Vehicle Maintenance System
// Stage 0: Create Logger class for request/response logging
class Logger {
    private static final String LOG_FILE = "vehicle_maintenance.log";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Method to log API requests and responses
    public static void log(String level, String operation, String details) {
        try (FileWriter writer = new FileWriter(LOG_FILE, true)) {
            String timestamp = LocalDateTime.now().format(formatter);
            String logEntry = String.format("[%s] [%s] %s: %s%n", timestamp, level, operation, details);
            writer.write(logEntry);
            writer.flush();
        } catch (IOException e) {
            System.err.println("Error writing to log file: " + e.getMessage());
        }
    }
    
    // Method to log successful operations
    public static void logSuccess(String operation, String details) {
        log("SUCCESS", operation, details);
    }
    
    // Method to log errors
    public static void logError(String operation, String error) {
        log("ERROR", operation, error);
    }
    
    // Method to log info
    public static void logInfo(String operation, String info) {
        log("INFO", operation, info);
    }
    
    // Method to log API calls
    public static void logApiCall(String method, String parameters) {
        logInfo("API_CALL", method + " - " + parameters);
    }
    
    // Method to log API responses
    public static void logApiResponse(String method, String response) {
        logInfo("API_RESPONSE", method + " - " + response);
    }
}

// Vehicle class to store vehicle information
// Stage 1: Create Vehicle class with all required properties
class Vehicle {
    private String vehicleId;
    private String vehicleName;
    private String vehicleType;
    private String model;
    private int year;
    
    // Constructor to initialize vehicle object
    public Vehicle(String vehicleId, String vehicleName, String vehicleType, String model, int year) {
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.vehicleType = vehicleType;
        this.model = model;
        this.year = year;
    }
    
    // Getter methods
    public String getVehicleId() { 
        return vehicleId; 
    }
    
    public String getVehicleName() { 
        return vehicleName; 
    }
    
    public String getVehicleType() { 
        return vehicleType; 
    }
    
    public String getModel() { 
        return model; 
    }
    
    public int getYear() { 
        return year; 
    }
    
    // Setter methods for updating vehicle details
    public void setVehicleName(String vehicleName) { 
        this.vehicleName = vehicleName; 
    }
    
    public void setVehicleType(String vehicleType) { 
        this.vehicleType = vehicleType; 
    }
    
    public void setModel(String model) { 
        this.model = model; 
    }
    
    public void setYear(int year) { 
        this.year = year; 
    }
    
    // Method to display vehicle details
    public void display() {
        System.out.println("Vehicle ID: " + vehicleId);
        System.out.println("Vehicle Name: " + vehicleName);
        System.out.println("Vehicle Type: " + vehicleType);
        System.out.println("Model: " + model);
        System.out.println("Year: " + year);
        System.out.println("-------------------");
    }
    
    // Method to get vehicle details as string for logging
    public String getDetails() {
        return String.format("ID: %s, Name: %s, Type: %s, Model: %s, Year: %d", 
                           vehicleId, vehicleName, vehicleType, model, year);
    }
}

// Vehicle Maintenance API class
// Stage 2-5: Implement all API methods with logging
class VehicleMaintenanceAPI {
    private ArrayList<Vehicle> vehicles;
    private static int counter = 2001;
    
    // Constructor to initialize the API
    public VehicleMaintenanceAPI() {
        vehicles = new ArrayList<>();
        Logger.logInfo("API_INITIALIZATION", "Vehicle Maintenance API initialized");
    }
    
    // Stage 2: Add Vehicle API method
    // Returns vehicle ID after adding vehicle to the list
    public String addVehicle(String vehicleName, String vehicleType, String model, int year) {
        // Log API call
        String params = String.format("Name: %s, Type: %s, Model: %s, Year: %d", 
                                    vehicleName, vehicleType, model, year);
        Logger.logApiCall("addVehicle", params);
        
        try {
            // Generate unique vehicle ID
            String vehicleId = "VH" + counter++;
            
            // Create new vehicle object
            Vehicle vehicle = new Vehicle(vehicleId, vehicleName, vehicleType, model, year);
            
            // Add vehicle to the list
            vehicles.add(vehicle);
            
            // Log success
            Logger.logSuccess("addVehicle", "Vehicle added successfully with ID: " + vehicleId);
            Logger.logApiResponse("addVehicle", "Vehicle ID: " + vehicleId);
            
            // Return the generated vehicle ID
            return vehicleId;
            
        } catch (Exception e) {
            // Log error
            Logger.logError("addVehicle", "Error adding vehicle: " + e.getMessage());
            return null;
        }
    }
    
    // Stage 3: View All Vehicles API method
    // Displays all vehicles in the system
    public void viewAllVehicles() {
        // Log API call
        Logger.logApiCall("viewAllVehicles", "Requesting all vehicles");
        
        try {
            // Check if no vehicles exist
            if (vehicles.isEmpty()) {
                String message = "No vehicles found in the system";
                System.out.println(message);
                Logger.logApiResponse("viewAllVehicles", message);
                return;
            }
            
            // Display total count
            String countInfo = "Total Vehicles: " + vehicles.size();
            System.out.println(countInfo);
            
            // Display each vehicle
            for (Vehicle vehicle : vehicles) {
                vehicle.display();
                Logger.logInfo("VEHICLE_DISPLAY", vehicle.getDetails());
            }
            
            // Log success
            Logger.logSuccess("viewAllVehicles", countInfo + " vehicles displayed");
            Logger.logApiResponse("viewAllVehicles", countInfo);
            
        } catch (Exception e) {
            // Log error
            Logger.logError("viewAllVehicles", "Error viewing vehicles: " + e.getMessage());
        }
    }
    
    // Stage 4: Search Vehicle API method
    // Searches vehicle by ID and returns vehicle object
    public Vehicle searchVehicle(String vehicleId) {
        // Log API call
        Logger.logApiCall("searchVehicle", "Searching for vehicle ID: " + vehicleId);
        
        try {
            // Iterate through all vehicles
            for (Vehicle vehicle : vehicles) {
                // Check if vehicle ID matches
                if (vehicle.getVehicleId().equals(vehicleId)) {
                    // Log success
                    Logger.logSuccess("searchVehicle", "Vehicle found: " + vehicle.getDetails());
                    Logger.logApiResponse("searchVehicle", "Vehicle found");
                    return vehicle;
                }
            }
            
            // Log not found
            String message = "Vehicle not found with ID: " + vehicleId;
            Logger.logInfo("searchVehicle", message);
            Logger.logApiResponse("searchVehicle", "Vehicle not found");
            
            // Return null if vehicle not found
            return null;
            
        } catch (Exception e) {
            // Log error
            Logger.logError("searchVehicle", "Error searching vehicle: " + e.getMessage());
            return null;
        }
    }
    
    // Stage 5: Delete Vehicle API method
    // Deletes vehicle by ID and returns success status
    public boolean deleteVehicle(String vehicleId) {
        // Log API call
        Logger.logApiCall("deleteVehicle", "Deleting vehicle ID: " + vehicleId);
        
        try {
            // Iterate through all vehicles
            for (int i = 0; i < vehicles.size(); i++) {
                // Check if vehicle ID matches
                if (vehicles.get(i).getVehicleId().equals(vehicleId)) {
                    // Get vehicle details for logging
                    Vehicle deletedVehicle = vehicles.get(i);
                    
                    // Remove vehicle from list
                    vehicles.remove(i);
                    
                    // Log success
                    Logger.logSuccess("deleteVehicle", "Vehicle deleted: " + deletedVehicle.getDetails());
                    Logger.logApiResponse("deleteVehicle", "Delete successful");
                    
                    // Return success
                    return true;
                }
            }
            
            // Log not found
            String message = "Vehicle not found for deletion: " + vehicleId;
            Logger.logInfo("deleteVehicle", message);
            Logger.logApiResponse("deleteVehicle", "Vehicle not found");
            
            // Return failure if vehicle not found
            return false;
            
        } catch (Exception e) {
            // Log error
            Logger.logError("deleteVehicle", "Error deleting vehicle: " + e.getMessage());
            return false;
        }
    }
    
    // Helper method to get vehicle by ID
    public Vehicle getVehicleById(String vehicleId) {
        return searchVehicle(vehicleId);
    }
    
    // Method to get total vehicle count
    public int getVehicleCount() {
        return vehicles.size();
    }
}

// Main class for Vehicle Maintenance System
// Stage 6: Implement main menu system with logging
public class VehicleMaintenanceSystemFinal {
    private static VehicleMaintenanceAPI api = new VehicleMaintenanceAPI();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        // Log application start
        Logger.logInfo("APPLICATION_START", "Vehicle Maintenance System started");
        
        boolean running = true;
        
        System.out.println("=================================");
        System.out.println("VEHICLE MAINTENANCE SCHEDULER");
        System.out.println("=================================");
        System.out.println("With Logging Middleware");
        System.out.println("=================================");
        
        while (running) {
            // Display main menu
            displayMainMenu();
            
            System.out.print("Enter your choice: ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                // Log user choice
                Logger.logInfo("USER_ACTION", "Menu choice: " + choice);
                
                // Process user choice
                switch (choice) {
                    case 1:
                        addVehicleMenu();
                        break;
                    case 2:
                        viewAllVehiclesMenu();
                        break;
                    case 3:
                        searchVehicleMenu();
                        break;
                    case 4:
                        deleteVehicleMenu();
                        break;
                    case 5:
                        running = false;
                        System.out.println("Thank you for using Vehicle Maintenance Scheduler!");
                        System.out.println("Goodbye!");
                        Logger.logInfo("APPLICATION_END", "Vehicle Maintenance System ended by user");
                        break;
                    default:
                        System.out.println("Invalid choice! Please enter a number between 1 and 5.");
                        Logger.logInfo("USER_ACTION", "Invalid menu choice: " + choice);
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a valid number.");
                Logger.logError("USER_INPUT", "Invalid input: " + e.getMessage());
                scanner.nextLine(); // clear invalid input
            }
        }
        
        // Close scanner
        scanner.close();
        Logger.logInfo("APPLICATION_END", "Scanner closed, application terminated");
    }
    
    // Method to display main menu
    private static void displayMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Add Vehicle");
        System.out.println("2. View All Vehicles");
        System.out.println("3. Search Vehicle");
        System.out.println("4. Delete Vehicle");
        System.out.println("5. Exit");
        System.out.println("-----------------");
    }
    
    // Method to handle add vehicle menu
    private static void addVehicleMenu() {
        System.out.println("\n--- ADD NEW VEHICLE ---");
        
        try {
            System.out.print("Enter vehicle name: ");
            String vehicleName = scanner.nextLine();
            
            System.out.print("Enter vehicle type (Car/Bike/Truck/etc): ");
            String vehicleType = scanner.nextLine();
            
            System.out.print("Enter vehicle model: ");
            String model = scanner.nextLine();
            
            System.out.print("Enter vehicle year: ");
            int year = scanner.nextInt();
            scanner.nextLine();
            
            // Validate year
            if (year < 1900 || year > 2024) {
                System.out.println("Invalid year! Please enter a year between 1900 and 2024.");
                Logger.logError("VALIDATION", "Invalid year entered: " + year);
                return;
            }
            
            // Add vehicle using API
            String vehicleId = api.addVehicle(vehicleName, vehicleType, model, year);
            
            if (vehicleId != null) {
                System.out.println("\nVehicle added successfully!");
                System.out.println("Vehicle ID: " + vehicleId);
                System.out.println("Please save this ID for future reference.");
                Logger.logInfo("USER_ACTION", "Vehicle added successfully: " + vehicleId);
            } else {
                System.out.println("Failed to add vehicle. Please try again.");
                Logger.logError("USER_ACTION", "Failed to add vehicle");
            }
            
        } catch (Exception e) {
            System.out.println("Error adding vehicle! Please check your input and try again.");
            Logger.logError("USER_INPUT", "Error in add vehicle menu: " + e.getMessage());
            scanner.nextLine(); // clear invalid input
        }
    }
    
    // Method to handle view all vehicles menu
    private static void viewAllVehiclesMenu() {
        System.out.println("\n--- ALL VEHICLES ---");
        api.viewAllVehicles();
        Logger.logInfo("USER_ACTION", "Viewed all vehicles");
    }
    
    // Method to handle search vehicle menu
    private static void searchVehicleMenu() {
        System.out.println("\n--- SEARCH VEHICLE ---");
        System.out.print("Enter Vehicle ID: ");
        String vehicleId = scanner.nextLine();
        
        // Search vehicle using API
        Vehicle vehicle = api.searchVehicle(vehicleId);
        
        if (vehicle != null) {
            System.out.println("Vehicle found!");
            vehicle.display();
            Logger.logInfo("USER_ACTION", "Vehicle search successful: " + vehicleId);
        } else {
            System.out.println("Vehicle not found with ID: " + vehicleId);
            Logger.logInfo("USER_ACTION", "Vehicle search failed: " + vehicleId);
        }
    }
    
    // Method to handle delete vehicle menu
    private static void deleteVehicleMenu() {
        System.out.println("\n--- DELETE VEHICLE ---");
        System.out.print("Enter Vehicle ID: ");
        String vehicleId = scanner.nextLine();
        
        // Search vehicle first
        Vehicle vehicle = api.searchVehicle(vehicleId);
        
        if (vehicle != null) {
            System.out.println("Vehicle found:");
            vehicle.display();
            
            System.out.print("Are you sure you want to delete this vehicle? (Y/N): ");
            String confirm = scanner.nextLine();
            
            if (confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("YES")) {
                // Delete vehicle using API
                if (api.deleteVehicle(vehicleId)) {
                    System.out.println("Vehicle deleted successfully!");
                    Logger.logInfo("USER_ACTION", "Vehicle deleted successfully: " + vehicleId);
                } else {
                    System.out.println("Failed to delete vehicle. Please try again.");
                    Logger.logError("USER_ACTION", "Failed to delete vehicle: " + vehicleId);
                }
            } else {
                System.out.println("Deletion cancelled.");
                Logger.logInfo("USER_ACTION", "Vehicle deletion cancelled: " + vehicleId);
            }
        } else {
            System.out.println("Vehicle not found with ID: " + vehicleId);
            Logger.logInfo("USER_ACTION", "Delete failed - vehicle not found: " + vehicleId);
        }
    }
}
