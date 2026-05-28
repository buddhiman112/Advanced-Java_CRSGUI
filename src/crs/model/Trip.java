package crs.model;

import java.io.Serializable;
import java.time.LocalDate;


public class Trip implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Unique identifier for this trip */
    private String tripId;

    /** Destination location */
    private String destination;

    /** Brief description of the trip purpose */
    private String description;

    /** Trip departure date */
    private LocalDate startDate;

    /** Trip return date */
    private LocalDate endDate;

    /** Maximum number of volunteers allowed */
    private int capacity;

    /** Current number of accepted volunteers */
    private int enrolled;

    /** Staff username who organized this trip */
    private String organizedBy;

    /** Status of trip: OPEN, CLOSED, COMPLETED */
    private String status;

    /**
     * Constructs a Trip with all required details.
     * @param tripId unique trip identifier
     * @param destination where the trip goes
     * @param description trip purpose
     * @param startDate departure date
     * @param endDate return date
     * @param capacity max volunteers
     * @param organizedBy staff username
     */
    public Trip(String tripId, String destination, String description,
                LocalDate startDate, LocalDate endDate, int capacity, String organizedBy) {
        this.tripId = tripId;
        this.destination = destination;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.capacity = capacity;
        this.organizedBy = organizedBy;
        this.enrolled = 0;
        this.status = "OPEN";
    }

    // --- Getters and Setters ---

    /** @return trip ID */
    public String getTripId() { return tripId; }

    /** @return destination */
    public String getDestination() { return destination; }

    /** @param destination updated destination */
    public void setDestination(String destination) { this.destination = destination; }

    /** @return description */
    public String getDescription() { return description; }

    /** @param description updated description */
    public void setDescription(String description) { this.description = description; }

    /** @return start date */
    public LocalDate getStartDate() { return startDate; }

    /** @param startDate updated start date */
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    /** @return end date */
    public LocalDate getEndDate() { return endDate; }

    /** @param endDate updated end date */
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    /** @return capacity */
    public int getCapacity() { return capacity; }

    /** @param capacity updated capacity */
    public void setCapacity(int capacity) { this.capacity = capacity; }

    /** @return enrolled count */
    public int getEnrolled() { return enrolled; }

    /** @param enrolled updated enrolled count */
    public void setEnrolled(int enrolled) { this.enrolled = enrolled; }

    /** @return organizer username */
    public String getOrganizedBy() { return organizedBy; }

    /** @return trip status */
    public String getStatus() { return status; }

    /** @param status new status */
    public void setStatus(String status) { this.status = status; }

    /**
     * Checks if this trip still has available spots.
     * @return true if enrolled < capacity
     */
    public boolean hasCapacity() { return enrolled < capacity; }

    /**
     * Returns string representation of the trip.
     * @return formatted trip string
     */
    @Override
    public String toString() {
        return tripId + " | " + destination + " | " + startDate + " - " + endDate
                + " | Capacity: " + enrolled + "/" + capacity + " | " + status;
    }
}
