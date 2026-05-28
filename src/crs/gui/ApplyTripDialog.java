package crs.gui;

import crs.model.Application;
import crs.util.DataStore;
import crs.util.UIHelper;

import javax.swing.*;
import java.awt.*;


public class ApplyTripDialog extends JDialog {

    /** Volunteer's username submitting the application */
    private String volunteerUsername;

    /** ID of the trip being applied for */
    private String tripId;

    /** Optional text area for the volunteer's cover note */
    private JTextArea noteArea;

    /**
     * Constructs the Apply Trip dialog.
     * @param parent parent JFrame
     * @param volunteerUsername the applying volunteer's username
     * @param tripId the target trip ID
     */
    public ApplyTripDialog(JFrame parent, String volunteerUsername, String tripId) {
        super(parent, "Apply for Trip: " + tripId, true);
        this.volunteerUsername = volunteerUsername;
        this.tripId = tripId;
        setSize(380, 250);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
    }

    /**
     * Sets up the dialog layout with a note text area and Submit/Cancel buttons.
     */
    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UIHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Trip info label at top
        JLabel infoLabel = new JLabel("Applying for Trip ID: " + tripId);
        infoLabel.setFont(UIHelper.LABEL_FONT);

        // Note area
        JLabel noteLabel = UIHelper.createLabel("Cover Note (optional):");
        noteArea = new JTextArea(4, 25);
        noteArea.setFont(UIHelper.BODY_FONT);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        JScrollPane noteScroll = new JScrollPane(noteArea);

        JPanel notePanel = new JPanel(new BorderLayout(4, 4));
        notePanel.setBackground(UIHelper.BG_COLOR);
        notePanel.add(noteLabel, BorderLayout.NORTH);
        notePanel.add(noteScroll, BorderLayout.CENTER);

        // Buttons
        JButton submitBtn = UIHelper.createButton("Submit");
        JButton cancelBtn = UIHelper.createButton("Cancel");
        submitBtn.addActionListener(e -> handleSubmit());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(UIHelper.BG_COLOR);
        btnPanel.add(submitBtn);
        btnPanel.add(cancelBtn);

        panel.add(infoLabel, BorderLayout.NORTH);
        panel.add(notePanel, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        add(panel);
    }

    /**
     * Handles the Submit button.
     * Creates a new Application with PENDING status and saves to DataStore.
     */
    private void handleSubmit() {
        String note = noteArea.getText().trim();

        // Generate ID and create application
        String appId = DataStore.getInstance().generateAppId();
        Application app = new Application(appId, volunteerUsername, tripId, note);
        DataStore.getInstance().addApplication(app);
        DataStore.getInstance().saveToFile();

        UIHelper.showInfo(this, "Application submitted! Your Application ID is: " + appId
                + "\nStatus: PENDING — Staff will review your application.");
        dispose();
    }
}
