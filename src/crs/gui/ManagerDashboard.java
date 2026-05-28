package crs.gui;

import crs.model.User;
import crs.model.Staff;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManagerDashboard extends JFrame {

    private User currentUser;
    private JTable staffTable;
    private DefaultTableModel staffTableModel;

    public ManagerDashboard(User user) {
        this.currentUser = user;

        setTitle("CRS - Manager Dashboard | " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initComponents();
        loadStaffData();
    }

    private void initComponents() {

        setJMenuBar(buildMenuBar());

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(new Color(70, 70, 70));

        JLabel welcome = new JLabel(" Logged in as: " + currentUser.getFullName() + " [MANAGER]");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(UIHelper.BODY_FONT);
        topBar.add(welcome);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIHelper.BODY_FONT);

        tabs.addTab("Staff Records", buildStaffPanel());
        tabs.addTab("All Users", buildAllUsersPanel());
        tabs.addTab("All Trips", buildAllTripsPanel());
        tabs.addTab("Applications", buildApplicationsPanel());

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Bottom
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(UIHelper.BG_COLOR);

        JButton logoutBtn = UIHelper.createButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        bottomBar.add(logoutBtn);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(UIHelper.BODY_FONT);

        JMenuItem saveItem = new JMenuItem("Save Data");
        saveItem.addActionListener(e -> {
            DataStore.getInstance().saveToFile();
            UIHelper.showInfo(this, "Data saved successfully.");
        });

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    // ================= STAFF PANEL =================
    private JPanel buildStaffPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(UIHelper.BG_COLOR);

        String[] columns = {"Username", "Full Name", "Staff ID", "Role"};

        staffTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        staffTable = new JTable(staffTableModel);
        UIHelper.styleTable(staffTable);

        JScrollPane scrollPane = new JScrollPane(staffTable);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG_COLOR);

        JButton addBtn = UIHelper.createButton("Add Staff");
        JButton refreshBtn = UIHelper.createButton("Refresh");

        addBtn.addActionListener(e -> openAddStaffDialog());
        refreshBtn.addActionListener(e -> loadStaffData());

        btnPanel.add(addBtn);
        btnPanel.add(refreshBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void openAddStaffDialog() {
        AddStaffDialog dialog = new AddStaffDialog(this);
        dialog.setVisible(true);
        loadStaffData();
    }

    private void loadStaffData() {
        staffTableModel.setRowCount(0);

        for (Staff s : DataStore.getInstance().getStaffList()) {
            staffTableModel.addRow(new Object[]{
                    s.getUsername(),
                    s.getFullName(),
                    s.getStaffId(),
                    s.getRole()
            });
        }
    }

    // ================= USERS PANEL =================
    private JPanel buildAllUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG_COLOR);

        String[] cols = {"Username", "Full Name", "Role"};

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        UIHelper.styleTable(table);

        loadUsers(model);

        JButton refreshBtn = UIHelper.createButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsers(model));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadUsers(DefaultTableModel model) {
        model.setRowCount(0);

        DataStore.getInstance().getManagers().forEach(m ->
                model.addRow(new Object[]{m.getUsername(), m.getFullName(), "MANAGER"}));

        DataStore.getInstance().getStaffList().forEach(s ->
                model.addRow(new Object[]{s.getUsername(), s.getFullName(), "STAFF"}));

        DataStore.getInstance().getVolunteers().forEach(v ->
                model.addRow(new Object[]{v.getUsername(), v.getFullName(), "VOLUNTEER"}));
    }

    // ================= TRIPS PANEL =================
    private JPanel buildAllTripsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG_COLOR);

        String[] cols = {"Trip ID", "Destination", "Start", "End", "Capacity", "Enrolled", "Status"};

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        DataStore.getInstance().getTrips().forEach(t ->
                model.addRow(new Object[]{
                        t.getTripId(),
                        t.getDestination(),
                        t.getStartDate(),
                        t.getEndDate(),
                        t.getCapacity(),
                        t.getEnrolled(),
                        t.getStatus()
                }));

        JTable table = new JTable(model);
        UIHelper.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ================= APPLICATION PANEL (FIXED) =================
    private JPanel buildApplicationsPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG_COLOR);

        String[] cols = {"App ID", "Volunteer", "Trip ID", "Date", "Status"};

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        UIHelper.styleTable(table);

        loadApplications(model);

        JButton approveBtn = UIHelper.createButton("Approve");
        JButton rejectBtn = UIHelper.createButton("Reject");
        JButton refreshBtn = UIHelper.createButton("Refresh");

        approveBtn.addActionListener(e -> updateApplicationStatus(table, model, "Approved"));
        rejectBtn.addActionListener(e -> updateApplicationStatus(table, model, "Rejected"));
        refreshBtn.addActionListener(e -> loadApplications(model));

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(UIHelper.BG_COLOR);

        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadApplications(DefaultTableModel model) {
        model.setRowCount(0);

        DataStore.getInstance().getApplications().forEach(a ->
                model.addRow(new Object[]{
                        a.getApplicationId(),
                        a.getVolunteerUsername(),
                        a.getTripId(),
                        a.getApplicationDate(),
                        a.getStatus()
                }));
    }

    private void updateApplicationStatus(JTable table, DefaultTableModel model, String status) {

        int row = table.getSelectedRow();

        if (row == -1) {
            UIHelper.showError(this, "Select an application first.");
            return;
        }

        String appId = model.getValueAt(row, 0).toString();

        DataStore.getInstance().getApplications().forEach(a -> {
            if (a.getApplicationId().toString().equals(appId)) {
                a.setStatus(status);
            }
        });

        UIHelper.showInfo(this, "Application " + status);
        loadApplications(model);
    }

    // ================= LOGOUT =================
    private void logout() {
        DataStore.getInstance().saveToFile();
        dispose();
        new LoginFrame().setVisible(true);
    }
}