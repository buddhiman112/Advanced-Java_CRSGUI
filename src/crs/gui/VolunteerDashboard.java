package crs.gui;

import crs.model.*;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class VolunteerDashboard extends JFrame {

    /** The currently logged-in volunteer */
    private Volunteer currentVolunteer;

    /** Table for displaying available trips */
    private JTable tripsTable;

    /** Model for trips table */
    private DefaultTableModel tripsModel;

    /** Table for displaying this volunteer's applications */
    private JTable myAppsTable;

    /** Model for applications table */
    private DefaultTableModel myAppsModel;

    /**
     * Constructs the Volunteer Dashboard.
     * @param user the logged-in user (cast to Volunteer internally)
     */
    public VolunteerDashboard(User user) {
        // Find the full Volunteer object from DataStore
        this.currentVolunteer = DataStore.getInstance().getVolunteers().stream()
                .filter(v -> v.getUsername().equals(user.getUsername()))
                .findFirst().orElse(null);

        setTitle("CRS - Volunteer Dashboard | " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 600);
        setLocationRelativeTo(null);

        initComponents();
        loadTrips();
        loadMyApplications();
    }

    /**
     * Initialises the dashboard with menu bar, top status bar, tabs, and logout button.
     */
    private void initComponents() {
        setJMenuBar(buildMenuBar());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(new Color(70, 70, 70));
        JLabel welcome = new JLabel("  Logged in as: " + currentVolunteer.getFullName() + " [VOLUNTEER]");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(UIHelper.BODY_FONT);
        topBar.add(welcome);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIHelper.BODY_FONT);
        tabs.addTab("Available Trips", buildTripsPanel());
        tabs.addTab("My Applications", buildMyApplicationsPanel());
        tabs.addTab("My Profile", buildProfilePanel());

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(UIHelper.BG_COLOR);
        JButton logoutBtn = UIHelper.createButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        bottomBar.add(logoutBtn);

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
    }

    /**
     * Builds the menu bar.
     * @return configured JMenuBar
     */
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(UIHelper.BODY_FONT);
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        fileMenu.add(logoutItem);
        menuBar.add(fileMenu);
        return menuBar;
    }

    // ===================== TRIPS PANEL =====================

    /**
     * Builds the Available Trips tab.
     * Volunteers can select an OPEN trip and apply.
     * @return configured JPanel
     */
    private JPanel buildTripsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Trip ID", "Destination", "Description", "Start Date", "End Date", "Capacity", "Enrolled", "Status"};
        tripsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tripsTable = new JTable(tripsModel);
        UIHelper.styleTable(tripsTable);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG_COLOR);

        JButton applyBtn  = UIHelper.createButton("Apply for Trip");
        JButton refreshBtn = UIHelper.createButton("Refresh");

        applyBtn.addActionListener(e -> handleApply());
        refreshBtn.addActionListener(e -> loadTrips());

        btnPanel.add(applyBtn);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(tripsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Loads all OPEN trips from DataStore into the trips table.
     */
    private void loadTrips() {
        tripsModel.setRowCount(0);
        for (Trip t : DataStore.getInstance().getTrips()) {
            tripsModel.addRow(new Object[]{
                t.getTripId(), t.getDestination(), t.getDescription(),
                t.getStartDate(), t.getEndDate(), t.getCapacity(), t.getEnrolled(), t.getStatus()
            });
        }
    }

    /**
     * Handles the Apply for Trip button.
     * Checks for selection, validates eligibility, and opens the application dialog.
     */
    private void handleApply() {
        int row = tripsTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showError(this, "Please select a trip to apply for.");
            return;
        }

        String tripId = (String) tripsModel.getValueAt(row, 0);
        String status = (String) tripsModel.getValueAt(row, 7);

        if (!"OPEN".equals(status)) {
            UIHelper.showError(this, "This trip is not open for applications.");
            return;
        }

        // Check if already applied
        boolean alreadyApplied = DataStore.getInstance().getApplications().stream()
                .anyMatch(a -> a.getVolunteerUsername().equals(currentVolunteer.getUsername())
                            && a.getTripId().equals(tripId));
        if (alreadyApplied) {
            UIHelper.showError(this, "You have already applied for this trip.");
            return;
        }

        // Open application dialog
        new ApplyTripDialog(this, currentVolunteer.getUsername(), tripId).setVisible(true);
        loadMyApplications();
    }

    // ===================== MY APPLICATIONS PANEL =====================

    /**
     * Builds the My Applications tab showing this volunteer's application statuses.
     * @return configured JPanel
     */
    private JPanel buildMyApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"App ID", "Trip ID", "Date Applied", "Status", "Note"};
        myAppsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        myAppsTable = new JTable(myAppsModel);
        UIHelper.styleTable(myAppsTable);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG_COLOR);

        JButton refreshBtn = UIHelper.createButton("Refresh");
        refreshBtn.addActionListener(e -> loadMyApplications());
        btnPanel.add(refreshBtn);

        JLabel infoLabel = new JLabel("  Your current application statuses are shown below.");
        infoLabel.setFont(UIHelper.BODY_FONT);

        panel.add(infoLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(myAppsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Loads only this volunteer's applications into the My Applications table.
     */
    private void loadMyApplications() {
        myAppsModel.setRowCount(0);
        String myUsername = currentVolunteer.getUsername();
        DataStore.getInstance().getApplications().stream()
                .filter(a -> a.getVolunteerUsername().equals(myUsername))
                .forEach(a -> myAppsModel.addRow(new Object[]{
                    a.getApplicationId(), a.getTripId(),
                    a.getApplicationDate(), a.getStatus(), a.getNote()
                }));
    }

    // ===================== PROFILE PANEL =====================

    /**
     * Builds the My Profile tab where volunteers can view and update their details.
     * @return configured JPanel
     */
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Editable profile fields
        JTextField fullNameField = UIHelper.createTextField(20);
        fullNameField.setText(currentVolunteer.getFullName());

        JTextField emailField = UIHelper.createTextField(20);
        emailField.setText(currentVolunteer.getEmail());

        JTextField phoneField = UIHelper.createTextField(20);
        phoneField.setText(currentVolunteer.getPhone());

        JTextField ageField = UIHelper.createTextField(20);
        ageField.setText(String.valueOf(currentVolunteer.getAge()));

        JTextField skillsField = UIHelper.createTextField(20);
        skillsField.setText(currentVolunteer.getSkills());

        // Username — read-only
        JTextField usernameField = UIHelper.createTextField(20);
        usernameField.setText(currentVolunteer.getUsername());
        usernameField.setEditable(false);
        usernameField.setBackground(new Color(220, 220, 220));

        String[] labels = {"Username (read-only):", "Full Name:", "Email:", "Phone:", "Age:", "Skills:"};
        JTextField[] fields = {usernameField, fullNameField, emailField, phoneField, ageField, skillsField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            panel.add(UIHelper.createLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        // Save Profile button
        JButton saveBtn = UIHelper.createButton("Save Profile");
        saveBtn.addActionListener(e -> {
            String fn  = fullNameField.getText().trim();
            String em  = emailField.getText().trim();
            String ph  = phoneField.getText().trim();
            String sk  = skillsField.getText().trim();
            String ageStr = ageField.getText().trim();

            if (fn.isEmpty() || em.isEmpty() || ph.isEmpty() || ageStr.isEmpty()) {
                UIHelper.showError(panel, "Name, email, phone, and age are required.");
                return;
            }

            int age;
            try {
                age = Integer.parseInt(ageStr);
                if (age < 16 || age > 100) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                UIHelper.showError(panel, "Age must be a number between 16 and 100.");
                return;
            }

            // Update volunteer object in DataStore
            currentVolunteer.setFullName(fn);
            currentVolunteer.setEmail(em);
            currentVolunteer.setPhone(ph);
            currentVolunteer.setAge(age);
            currentVolunteer.setSkills(sk);
            DataStore.getInstance().saveToFile();

            UIHelper.showInfo(panel, "Profile updated successfully.");
            setTitle("CRS - Volunteer Dashboard | " + fn);
        });

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(saveBtn, gbc);

        return panel;
    }

    /**
     * Saves data and returns to the login screen.
     */
    private void logout() {
        DataStore.getInstance().saveToFile();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
