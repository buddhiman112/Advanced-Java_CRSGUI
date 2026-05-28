package crs.model;


public class Staff extends User {
    private static final long serialVersionUID = 1L;

    /** Staff employee ID */
    private String staffId;

    /**
     * Constructs a Staff user.
     * @param username login username
     * @param password login password
     * @param fullName display name
     * @param staffId unique staff ID
     */
    public Staff(String username, String password, String fullName, String staffId) {
        super(username, password, fullName, "STAFF");
        this.staffId = staffId;
    }

    /** @return the staff ID */
    public String getStaffId() { return staffId; }

    /** @param staffId new staff ID */
    public void setStaffId(String staffId) { this.staffId = staffId; }

    /**
     * Returns string representation of Staff.
     * @return staff info string
     */
    @Override
    public String toString() {
        return super.toString() + " | ID: " + staffId;
    }
}
