package crs.model;

import java.io.Serializable;
import java.time.LocalDate;


public class Application implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Unique application identifier */
    private String applicationId;

    /** Username of the volunteer who applied */
    private String volunteerUsername;

    /** ID of the trip applied for */
    private String tripId;

    /** Date when application was submitted */
    private LocalDate applicationDate;

    /** Application status: PENDING, APPROVED, REJECTED */
    private String status;

    /** Optional cover note from volunteer */
    private String note;

    /**
     * Constructs an Application with default PENDING status.
     * @param applicationId unique ID
     * @param volunteerUsername applicant's username
     * @param tripId target trip ID
     * @param note volunteer's message
     */
    public Application(String applicationId, String volunteerUsername,
                       String tripId, String note) {
        this.applicationId = applicationId;
        this.volunteerUsername = volunteerUsername;
        this.tripId = tripId;
        this.note = note;
        this.applicationDate = LocalDate.now();
        this.status = "PENDING";
    }

    // --- Getters and Setters ---

    /** @return application ID */
    public String getApplicationId() { return applicationId; }

    /** @return volunteer's username */
    public String getVolunteerUsername() { return volunteerUsername; }

    /** @return trip ID this application is for */
    public String getTripId() { return tripId; }

    /** @return date of application */
    public LocalDate getApplicationDate() { return applicationDate; }

    /** @return current application status */
    public String getStatus() { return status; }

    /** @param status updated status (PENDING/APPROVED/REJECTED) */
    public void setStatus(String status) { this.status = status; }

    /** @return volunteer's note */
    public String getNote() { return note; }

    /** @param note updated note */
    public void setNote(String note) { this.note = note; }

    /**
     * Returns string representation of the application.
     * @return formatted application info
     */
    @Override
    public String toString() {
        return applicationId + " | Volunteer: " + volunteerUsername
                + " | Trip: " + tripId + " | Status: " + status + " | Date: " + applicationDate;
    }
}
