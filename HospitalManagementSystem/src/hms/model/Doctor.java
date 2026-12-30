package hms.model;

public class Doctor extends Person {
    private static final long serialVersionUID = 1L;

    private final Department department;
    private final double consultationFee;
    private boolean available = true;

    public Doctor(String id, String name, int age, String phone, Department department, double consultationFee) {
        super(id, name, age, phone);
        if (department == null) {
            throw new IllegalArgumentException("Please select a department.");
        }
        if (consultationFee <= 0) {
            throw new IllegalArgumentException("Consultation fee must be greater than zero.");
        }
        this.department = department;
        this.consultationFee = consultationFee;
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    public Department getDepartment() {
        return department;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return getId() + " - Dr. " + getName() + " (" + department + ")";
    }
}
