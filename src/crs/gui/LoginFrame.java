package crs.gui;

import crs.model.User;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import java.awt.*;


public class LoginFrame extends JFrame {

    /** Text field for entering username */
    private JTextField usernameField;

    /** Password field for entering password */
    private JPasswordField passwordField;

    /** Dropdown for selecting user role */
    private JComboBox<String> roleCombo;

    /** Login action button */
    private JButton loginButton;

    /** Cancel/exit button */
    private JButton cancelButton;

    /**
     * Constructs and displays the larger Login frame.
     * Initialises all components and lays them out as per the wireframe.
     */
    public LoginFrame() {
        setTitle("CRS - Crisis Relief System Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 520);  // Increased size for larger screen
        setLocationRelativeTo(null); // Centre on screen
        setResizable(false);

        initComponents();
        layoutComponents();
    }

    /**
     * Initialises all GUI components with default values and consistent styling.
     */
    private void initComponents() {
        usernameField = UIHelper.createTextField(25);  // Wider fields for larger window
        usernameField.putClientProperty("JTextField.placeholderText", "User Name");

        passwordField = UIHelper.createPasswordField(25);

        // Role selection dropdown — matches wireframe "Selecting role" label
        roleCombo = new JComboBox<>(new String[]{"Selecting role", "MANAGER", "STAFF", "VOLUNTEER"});
        roleCombo.setFont(UIHelper.BODY_FONT);
        roleCombo.setPreferredSize(new Dimension(180, 32));  // Slightly larger

        loginButton = UIHelper.createButton("Login");
        cancelButton = UIHelper.createButton("Cancel");

        // Wire up button actions
        loginButton.addActionListener(e -> handleLogin());
        cancelButton.addActionListener(e -> System.exit(0));
    }

    /**
     * Lays out all components using GridBagLayout with adjusted spacing for larger window.
     * Replicates the wireframe: labels on left, fields on right, buttons at bottom.
     */
    private void layoutComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UIHelper.BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));  // More padding

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);  // Increased spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Row 0: Username ---
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(UIHelper.createLabel("Enter User Name"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(usernameField, gbc);

        // --- Row 1: Password ---
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(UIHelper.createLabel("Enter password"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(passwordField, gbc);

        // --- Row 2: Role dropdown (left) + Login/Cancel buttons (right) ---
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(roleCombo, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));  // More button spacing
        buttonPanel.setBackground(UIHelper.BG_COLOR);
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 1; gbc.gridy = 2; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(buttonPanel, gbc);

        // --- Row 3: Sign up link for new volunteers ---
        JButton signUpBtn = UIHelper.createButton("New Volunteer? Sign Up");
        signUpBtn.setForeground(Color.BLACK);
        signUpBtn.addActionListener(e -> new SignUpDialog(LoginFrame.this).setVisible(true));

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 15, 15, 15);
        mainPanel.add(signUpBtn, gbc);

        add(mainPanel);
    }

    /**
     * Handles the Login button click.
     * Validates inputs, looks up user in DataStore, and opens the correct dashboard.
     * Shows error messages for invalid inputs or wrong credentials.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = (String) roleCombo.getSelectedItem();

        // --- Input validation ---
        if (username.isEmpty()) {
            UIHelper.showError(this, "Username cannot be empty.");
            return;
        }
        if (password.isEmpty()) {
            UIHelper.showError(this, "Password cannot be empty.");
            return;
        }
        if ("Selecting role".equals(role)) {
            UIHelper.showError(this, "Please select a role.");
            return;
        }

        // --- Credential check ---
        User user = DataStore.getInstance().findUser(username, password, role);
        if (user == null) {
            UIHelper.showError(this, "Invalid username, password, or role.");
            return;
        }

        // --- Open correct dashboard based on role ---
        dispose(); // Close login window
        switch (role) {
            case "MANAGER":
                new ManagerDashboard(user).setVisible(true);
                break;
            case "STAFF":
                new StaffDashboard(user).setVisible(true);
                break;
            case "VOLUNTEER":
                new VolunteerDashboard(user).setVisible(true);
                break;
        }
    }
}