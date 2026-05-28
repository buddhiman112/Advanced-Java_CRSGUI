package crs.gui;

import crs.model.*;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;


public class StaffDashboard extends JFrame {

    /** The currently logged-in staff member */
    private User currentUser;

    /** Table for displaying all trips */
    private JTable tripsTable;

    /** Table model for trips */
    private DefaultTableModel tripsModel;

    /** Table for displaying applications */
    private JTable appsTable;

    /** Table model for applications */
    private DefaultTableModel appsModel;

    /**
     * Constructs the Staff Dashboard.
     * @param user the logged-in staff member
     */
    public StaffDashboard(User user) {
        this.currentUser = user;
        setTitle("CRS - Staff Dashboard | " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 620);
        setLocationRelativeTo(null);

        initComponents();
        loadTrips();
        loadApplications();
    }

    /**
     * Sets up the dashboard layout with menu, status bar, tabbed panels, and logout.
     */
    private void initComponents() {
        setJMenuBar(buildMenuBar());

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(new Color(70, 70, 70));
        JLabel welcome = new JLabel("  Logged in as: " + currentUser.getFullName() + " [STAFF]");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(UIHelper.BODY_FONT);
        topBar.add(welcome);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIHelper.BODY_FONT);
        tabs.addTab("Trips", buildTripsPanel());
        tabs.addTab("Manage Applications", buildApplicationsPanel());
        tabs.addTab("Volunteers List", buildVolunteersPanel());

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
     * Builds the menu bar with File options.
     * @return configured JMenuBar
     */
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(UIHelper.BODY_FONT);

        JMenuItem saveItem = new JMenuItem("Save Data");
        saveItem.addActionListener(e -> {
            DataStore.getInstance().saveToFile();
            UIHelper.showInfo(this, "Data saved.");
        });
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());

        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        menuBar.add(fileMenu);
        return menuBar;
    }

    // ===================== TRIPS PANEL =====================

    /**
     * Builds the Trips management tab.
     * Shows all trips in a table; buttons to add new trips.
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

        JButton addTripBtn = UIHelper.createButton("Add Trip");
        addTripBtn.addActionListener(e -> {
            new AddTripDialog(this, currentUser.getUsername()).setVisible(true);
            loadTrips();
        });

        JButton refreshBtn = UIHelper.createButton("Refresh");
        refreshBtn.addActionListener(e -> loadTrips());

        btnPanel.add(addTripBtn);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(tripsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Loads all trips from DataStore into the trips table.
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

    // APPLICATIONS PANEL

    /**
     * Builds the Manage Applications tab.
     * Staff can approve or reject PENDING applications from this panel.
     * @return configured JPanel
     */
    private JPanel buildApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"App ID", "Volunteer", "Trip ID", "Date Applied", "Status", "Note"};
        appsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        appsTable = new JTable(appsModel);
        UIHelper.styleTable(appsTable);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG_COLOR);

        JButton approveBtn = UIHelper.createButton("Approve");
        JButton rejectBtn  = UIHelper.createButton("Reject");
        JButton refreshBtn = UIHelper.createButton("Refresh");

        approveBtn.addActionListener(e -> updateApplicationStatus("APPROVED"));
        rejectBtn.addActionListener(e -> updateApplicationStatus("REJECTED"));
        refreshBtn.addActionListener(e -> loadApplications());

        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(appsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Loads all applications from DataStore into the applications table.
     */
    private void loadApplications() {
        appsModel.setRowCount(0);
        for (Application a : DataStore.getInstance().getApplications()) {
            appsModel.addRow(new Object[]{
                a.getApplicationId(), a.getVolunteerUsername(),
                a.getTripId(), a.getApplicationDate(), a.getStatus(), a.getNote()
            });
        }
    }

    /**
     * Updates the status of the selected application.
     * Also increments trip enrolled count when approving.
     * @param newStatus "APPROVED" or "REJECTED"
     */
    private void updateApplicationStatus(String newStatus) {
        int row = appsTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showError(this, "Please select an application.");
            return;
        }

        String appId = (String) appsModel.getValueAt(row, 0);
        String currentStatus = (String) appsModel.getValueAt(row, 4);

        if (!"PENDING".equals(currentStatus)) {
            UIHelper.showError(this, "Only PENDING applications can be changed.");
            return;
        }

        // Find and update application in DataStore
        List<Application> apps = DataStore.getInstance().getApplications();
        for (Application a : apps) {
            if (a.getApplicationId().equals(appId)) {
                a.setStatus(newStatus);

                // If approving, increment trip's enrolled count
                if ("APPROVED".equals(newStatus)) {
                    for (Trip t : DataStore.getInstance().getTrips()) {
                        if (t.getTripId().equals(a.getTripId())) {
                            if (!t.hasCapacity()) {
                                UIHelper.showError(this, "Trip is already at full capacity.");
                                a.setStatus("PENDING"); // Revert
                                return;
                            }
                            t.setEnrolled(t.getEnrolled() + 1);
                            if (!t.hasCapacity()) t.setStatus("CLOSED");
                            break;
                        }
                    }
                }
                break;
            }
        }

        DataStore.getInstance().saveToFile();
        UIHelper.showInfo(this, "Application " + newStatus.toLowerCase() + " successfully.");
        loadApplications();
        loadTrips();
    }

    // VOLUNTEERS PANEL

    /**
     * Builds a read-only listing of all registered volunteers.
     * @return configured JPanel
     */
    private JPanel buildVolunteersPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Username", "Full Name", "Email", "Phone", "Age", "Skills"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        DataStore.getInstance().getVolunteers().forEach(v ->
            model.addRow(new Object[]{
                v.getUsername(), v.getFullName(), v.getEmail(),
                v.getPhone(), v.getAge(), v.getSkills()
            }));

        JTable table = new JTable(model);
        UIHelper.styleTable(table);

        JButton refreshBtn = UIHelper.createButton("Refresh");
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            DataStore.getInstance().getVolunteers().forEach(v ->
                model.addRow(new Object[]{
                    v.getUsername(), v.getFullName(), v.getEmail(),
                    v.getPhone(), v.getAge(), v.getSkills()
                }));
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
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
