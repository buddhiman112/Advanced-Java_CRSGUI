package crs.gui;

import crs.model.Staff;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import java.awt.*;


public class AddStaffDialog extends JDialog {

    /** Field for new staff's username */
    private JTextField usernameField;

    /** Field for new staff's password */
    private JPasswordField passwordField;

    /** Field for new staff's full name */
    private JTextField fullNameField;

    /** Field for new staff's employee ID */
    private JTextField staffIdField;

    /**
     * Constructs the dialog as a modal child of the given parent.
     * @param parent the parent JFrame
     */
    public AddStaffDialog(JFrame parent) {
        super(parent, "Add New Staff Member", true); // true = modal
        setSize(380, 280);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
    }

    /**
     * Initialises and lays out all form components using GridBagLayout.
     */
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Form fields ---
        usernameField  = UIHelper.createTextField(15);
        passwordField  = UIHelper.createPasswordField(15);
        fullNameField  = UIHelper.createTextField(15);
        staffIdField   = UIHelper.createTextField(15);

        // Row 0: Username
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(UIHelper.createLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Row 1: Password
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(UIHelper.createLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        // Row 2: Full Name
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(UIHelper.createLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        panel.add(fullNameField, gbc);

        // Row 3: Staff ID
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(UIHelper.createLabel("Staff ID:"), gbc);
        gbc.gridx = 1;
        panel.add(staffIdField, gbc);

        // Row 4: Buttons
        JButton addBtn    = UIHelper.createButton("Add Staff");
        JButton cancelBtn = UIHelper.createButton("Cancel");

        addBtn.addActionListener(e -> handleAdd());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.add(addBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);
    }

    /**
     * Handles the Add Staff button.
     * Validates all fields, checks for duplicate username, and saves to DataStore.
     */
    private void handleAdd() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String fullName = fullNameField.getText().trim();
        String staffId  = staffIdField.getText().trim();

        // --- Validation: no empty fields ---
        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || staffId.isEmpty()) {
            UIHelper.showError(this, "All fields are required.");
            return;
        }

        // --- Validation: password length ---
        if (password.length() < 6) {
            UIHelper.showError(this, "Password must be at least 6 characters.");
            return;
        }

        // --- Validation: unique username ---
        if (DataStore.getInstance().usernameExists(username)) {
            UIHelper.showError(this, "Username already exists. Choose another.");
            return;
        }

        // --- Save to DataStore ---
        Staff newStaff = new Staff(username, password, fullName, staffId);
        DataStore.getInstance().addStaff(newStaff);
        DataStore.getInstance().saveToFile();

        UIHelper.showInfo(this, "Staff member '" + fullName + "' added successfully.");
        dispose(); // Close dialog
    }
}
