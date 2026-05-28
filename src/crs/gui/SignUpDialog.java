package crs.gui;

import crs.model.Volunteer;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import java.awt.*;


public class SignUpDialog extends JDialog {

    /** Username field */
    private JTextField usernameField;

    /** Password field */
    private JPasswordField passwordField;

    /** Confirm password field */
    private JPasswordField confirmPasswordField;

    /** Full name field */
    private JTextField fullNameField;

    /** Email field */
    private JTextField emailField;

    /** Phone field */
    private JTextField phoneField;

    /** Age field */
    private JTextField ageField;

    /** Skills/experience text area */
    private JTextArea skillsArea;

    /**
     * Constructs the Sign Up dialog as modal.
     * @param parent the parent JFrame
     */
    public SignUpDialog(JFrame parent) {
        super(parent, "Volunteer Sign Up", true);
        setSize(420, 440);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
    }

    /**
     * Lays out all registration form fields using GridBagLayout.
     */
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField       = UIHelper.createTextField(16);
        passwordField       = UIHelper.createPasswordField(16);
        confirmPasswordField = UIHelper.createPasswordField(16);
        fullNameField       = UIHelper.createTextField(16);
        emailField          = UIHelper.createTextField(16);
        phoneField          = UIHelper.createTextField(16);
        ageField            = UIHelper.createTextField(16);
        skillsArea          = new JTextArea(3, 16);
        skillsArea.setFont(UIHelper.BODY_FONT);
        skillsArea.setLineWrap(true);

        String[] labels = {
            "Username:", "Password:", "Confirm Password:",
            "Full Name:", "Email:", "Phone:", "Age:", "Skills:"
        };
        Component[] fields = {
            usernameField, passwordField, confirmPasswordField,
            fullNameField, emailField, phoneField, ageField,
            new JScrollPane(skillsArea)
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            panel.add(UIHelper.createLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add((Component) fields[i], gbc);
        }

        // Buttons
        JButton registerBtn = UIHelper.createButton("Register");
        JButton cancelBtn   = UIHelper.createButton("Cancel");
        registerBtn.addActionListener(e -> handleRegister());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.add(registerBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBorder(null);
        add(scrollPane);
    }

    /**
     * Handles the Register button.
     * Validates all form inputs and creates a new Volunteer in DataStore.
     */
    private void handleRegister() {
        String username  = usernameField.getText().trim();
        String password  = new String(passwordField.getPassword()).trim();
        String confirm   = new String(confirmPasswordField.getPassword()).trim();
        String fullName  = fullNameField.getText().trim();
        String email     = emailField.getText().trim();
        String phone     = phoneField.getText().trim();
        String ageStr    = ageField.getText().trim();
        String skills    = skillsArea.getText().trim();

        // --- Validate required fields ---
        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()
                || email.isEmpty() || phone.isEmpty() || ageStr.isEmpty()) {
            UIHelper.showError(this, "All fields except skills are required.");
            return;
        }

        // --- Validate passwords match ---
        if (!password.equals(confirm)) {
            UIHelper.showError(this, "Passwords do not match.");
            return;
        }

        // --- Validate password length ---
        if (password.length() < 6) {
            UIHelper.showError(this, "Password must be at least 6 characters.");
            return;
        }

        // --- Validate email format (basic check) ---
        if (!email.contains("@") || !email.contains(".")) {
            UIHelper.showError(this, "Please enter a valid email address.");
            return;
        }

        // --- Validate age ---
        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 16 || age > 100) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            UIHelper.showError(this, "Age must be a number between 16 and 100.");
            return;
        }

        // --- Check username uniqueness ---
        if (DataStore.getInstance().usernameExists(username)) {
            UIHelper.showError(this, "Username already taken. Choose another.");
            return;
        }

        // --- Register volunteer ---
        Volunteer v = new Volunteer(username, password, fullName, phone, email, skills, age);
        DataStore.getInstance().addVolunteer(v);
        DataStore.getInstance().saveToFile();

        UIHelper.showInfo(this, "Registration successful! You can now log in as a VOLUNTEER.");
        dispose();
    }
}
