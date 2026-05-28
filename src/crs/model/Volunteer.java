package crs.model;


public class Volunteer extends User {
    private static final long serialVersionUID = 1L;

    /** Volunteer's contact phone number */
    private String phone;

    /** Volunteer's email address */
    private String email;

    /** Volunteer's skills/experience description */
    private String skills;

    /** Volunteer's age */
    private int age;

    /**
     * Constructs a Volunteer user.
     * @param username login username
     * @param password login password
     * @param fullName display name
     * @param phone contact number
     * @param email email address
     * @param skills skills description
     * @param age volunteer's age
     */
    public Volunteer(String username, String password, String fullName,
                     String phone, String email, String skills, int age) {
        super(username, password, fullName, "VOLUNTEER");
        this.phone = phone;
        this.email = email;
        this.skills = skills;
        this.age = age;
    }

    // --- Getters and Setters ---

    /** @return phone number */
    public String getPhone() { return phone; }

    /** @param phone new phone number */
    public void setPhone(String phone) { this.phone = phone; }

    /** @return email address */
    public String getEmail() { return email; }

    /** @param email new email */
    public void setEmail(String email) { this.email = email; }

    /** @return skills description */
    public String getSkills() { return skills; }

    /** @param skills updated skills */
    public void setSkills(String skills) { this.skills = skills; }

    /** @return age */
    public int getAge() { return age; }

    /** @param age updated age */
    public void setAge(int age) { this.age = age; }

    /**
     * Returns string representation of Volunteer.
     * @return volunteer info string
     */
    @Override
    public String toString() {
        return super.toString() + " | Email: " + email + " | Phone: " + phone;
    }
}
