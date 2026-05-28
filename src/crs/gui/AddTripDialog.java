package crs.gui;

import crs.model.Trip;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


public class AddTripDialog extends JDialog {

    /** Destination input field */
    private JTextField destinationField;

    /** Description/purpose input field */
    private JTextField descriptionField;

    /** Start date (YYYY-MM-DD format) */
    private JTextField startDateField;

    /** End date (YYYY-MM-DD format) */
    private JTextField endDateField;

    /** Capacity input — max volunteers */
    private JTextField capacityField;

    /** Username of the organising staff member */
    private String organizedBy;

    /**
     * Constructs the dialog.
     * @param parent the parent JFrame
     * @param organizedBy the logged-in staff's username
     */
    public AddTripDialog(JFrame parent, String organizedBy) {
        super(parent, "Organize New Trip", true);
        this.organizedBy = organizedBy;
        setSize(420, 320);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
    }

    /**
     * Initialises and lays out all form fields using GridBagLayout.
     */
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        destinationField = UIHelper.createTextField(18);
        descriptionField = UIHelper.createTextField(18);
        startDateField   = UIHelper.createTextField(18);
        endDateField     = UIHelper.createTextField(18);
        capacityField    = UIHelper.createTextField(18);

        // Placeholder text hints
        startDateField.setText("YYYY-MM-DD");
        endDateField.setText("YYYY-MM-DD");

        String[] labels = {"Destination:", "Description:", "Start Date:", "End Date:", "Capacity:"};
        JTextField[] fields = {destinationField, descriptionField, startDateField, endDateField, capacityField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            panel.add(UIHelper.createLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        // Buttons
        JButton addBtn    = UIHelper.createButton("Add Trip");
        JButton cancelBtn = UIHelper.createButton("Cancel");
        addBtn.addActionListener(e -> handleAdd());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.add(addBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);
    }

    /**
     * Handles the Add Trip button.
     * Validates all fields, parses dates, and saves a new Trip to DataStore.
     */
    private void handleAdd() {
        String destination = destinationField.getText().trim();
        String description = descriptionField.getText().trim();
        String startStr    = startDateField.getText().trim();
        String endStr      = endDateField.getText().trim();
        String capStr      = capacityField.getText().trim();

        // --- Validate no empty fields ---
        if (destination.isEmpty() || description.isEmpty() || startStr.isEmpty()
                || endStr.isEmpty() || capStr.isEmpty()) {
            UIHelper.showError(this, "All fields are required.");
            return;
        }

        // --- Parse and validate dates ---
        LocalDate startDate, endDate;
        try {
            startDate = LocalDate.parse(startStr);
            endDate   = LocalDate.parse(endStr);
        } catch (DateTimeParseException e) {
            UIHelper.showError(this, "Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        if (!endDate.isAfter(startDate)) {
            UIHelper.showError(this, "End date must be after start date.");
            return;
        }

        // --- Parse capacity ---
        int capacity;
        try {
            capacity = Integer.parseInt(capStr);
            if (capacity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            UIHelper.showError(this, "Capacity must be a positive number.");
            return;
        }

        // --- Create and save trip ---
        String tripId = DataStore.getInstance().generateTripId();
        Trip trip = new Trip(tripId, destination, description, startDate, endDate, capacity, organizedBy);
        DataStore.getInstance().addTrip(trip);
        DataStore.getInstance().saveToFile();

        UIHelper.showInfo(this, "Trip '" + destination + "' created with ID: " + tripId);
        dispose();
    }
}
