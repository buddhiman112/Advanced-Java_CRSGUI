package crs.model;


public class Manager extends User {
    private static final long serialVersionUID = 1L;

    /** Department this manager belongs to */
    private String department;

    /**
     * Constructs a Manager user.
     * @param username login username
     * @param password login password
     * @param fullName display name
     * @param department manager's department
     */
    public Manager(String username, String password, String fullName, String department) {
        super(username, password, fullName, "MANAGER");
        this.department = department;
    }

    /** @return the department */
    public String getDepartment() { return department; }

    /** @param department new department to set */
    public void setDepartment(String department) { this.department = department; }

    /**
     * Returns string representation of Manager.
     * @return manager info string
     */
    @Override
    public String toString() {
        return super.toString() + " | Dept: " + department;
    }
}
