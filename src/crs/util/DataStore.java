package crs.util;

import crs.model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Path to the data file for persistence */
    private static final String DATA_FILE = "crs_data.dat";

    /** Singleton instance */
    private static DataStore instance;

    /** List of all managers */
    private List<Manager> managers;

    /** List of all staff members */
    private List<Staff> staffList;

    /** List of all volunteers */
    private List<Volunteer> volunteers;

    /** List of all trips */
    private List<Trip> trips;

    /** List of all applications */
    private List<Application> applications;

    /** Counter to generate unique trip IDs */
    private int tripCounter;

    /** Counter to generate unique application IDs */
    private int appCounter;

    /**
     * Private constructor — initializes empty lists and seeds default admin accounts.
     */
    private DataStore() {
        managers = new ArrayList<>();
        staffList = new ArrayList<>();
        volunteers = new ArrayList<>();
        trips = new ArrayList<>();
        applications = new ArrayList<>();
        tripCounter = 1;
        appCounter = 1;
        seedDefaultData();
    }

    /**
     * Returns the singleton DataStore instance.
     * Loads from file if available; otherwise creates fresh instance.
     * @return the DataStore singleton
     */
    public static DataStore getInstance() {
        if (instance == null) {
            instance = loadFromFile();
            if (instance == null) {
                instance = new DataStore();
            }
        }
        return instance;
    }

    /**
     * Seeds default accounts for demonstration/testing.
     * Creates one Manager, one Staff, and one Volunteer.
     */
    private void seedDefaultData() {
        managers.add(new Manager("admin", "admin123", "Admin Manager", "Operations"));
        staffList.add(new Staff("staff1", "staff123", "John Staff", "S001"));
        volunteers.add(new Volunteer("vol1", "vol123", "Alice Volunteer",
                "0412345678", "alice@email.com", "First Aid, Driving", 25));
    }


    /**
     * Finds a user across all roles by username and password.
     * @param username the username to search
     * @param password the password to verify
     * @param role the expected role (MANAGER/STAFF/VOLUNTEER)
     * @return matching User object, or null if not found
     */
    public User findUser(String username, String password, String role) {
        switch (role.toUpperCase()) {
            case "MANAGER":
                return managers.stream()
                    .filter(m -> m.getUsername().equals(username) && m.getPassword().equals(password))
                    .findFirst().orElse(null);
            case "STAFF":
                return staffList.stream()
                    .filter(s -> s.getUsername().equals(username) && s.getPassword().equals(password))
                    .findFirst().orElse(null);
            case "VOLUNTEER":
                return volunteers.stream()
                    .filter(v -> v.getUsername().equals(username) && v.getPassword().equals(password))
                    .findFirst().orElse(null);
            default:
                return null;
        }
    }

    /**
     * Checks if a username already exists across all roles.
     * @param username the username to check
     * @return true if username is taken
     */
    public boolean usernameExists(String username) {
        boolean inManagers = managers.stream().anyMatch(m -> m.getUsername().equals(username));
        boolean inStaff = staffList.stream().anyMatch(s -> s.getUsername().equals(username));
        boolean inVols = volunteers.stream().anyMatch(v -> v.getUsername().equals(username));
        return inManagers || inStaff || inVols;
    }

    // DATA ACCESS

    /** @return list of all managers */
    public List<Manager> getManagers() { return managers; }

    /** @return list of all staff */
    public List<Staff> getStaffList() { return staffList; }

    /** @return list of all volunteers */
    public List<Volunteer> getVolunteers() { return volunteers; }

    /** @return list of all trips */
    public List<Trip> getTrips() { return trips; }

    /** @return list of all applications */
    public List<Application> getApplications() { return applications; }

    // ===================== ADD ENTITIES =====================

    /**
     * Adds a new staff member to the system.
     * @param staff the Staff to add
     */
    public void addStaff(Staff staff) { staffList.add(staff); }

    /**
     * Adds a new volunteer to the system.
     * @param volunteer the Volunteer to add
     */
    public void addVolunteer(Volunteer volunteer) { volunteers.add(volunteer); }

    /**
     * Adds a new trip to the system.
     * @param trip the Trip to add
     */
    public void addTrip(Trip trip) { trips.add(trip); }

    /**
     * Adds a new application to the system.
     * @param app the Application to add
     */
    public void addApplication(Application app) { applications.add(app); }

    //ID GENERATORS

    /**
     * Generates a unique trip ID using an incrementing counter.
     * @return formatted trip ID (e.g., "TRIP005")
     */
    public String generateTripId() {
        return String.format("TRIP%03d", tripCounter++);
    }

    /**
     * Generates a unique application ID using an incrementing counter.
     * @return formatted app ID (e.g., "APP007")
     */
    public String generateAppId() {
        return String.format("APP%03d", appCounter++);
    }

    //  PERSISTENCE

    /**
     * Saves the entire DataStore to a binary file using Java serialization.
     * Displays error message to console if save fails.
     */
    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    /**
     * Loads the DataStore from the binary data file.
     * @return deserialized DataStore, or null if file not found/corrupt
     */
    private static DataStore loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            return (DataStore) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return null; // First run or corrupt file — start fresh
        }
    }
}
