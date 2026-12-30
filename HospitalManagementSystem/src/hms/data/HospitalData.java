package hms.data;

import hms.model.Appointment;
import hms.model.Bill;
import hms.model.Doctor;
import hms.model.Patient;

import java.io.Serializable;

/** Container for all repositories so the whole hospital can be saved in one file. */
public class HospitalData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Repository<Patient> patients = new Repository<>();
    private final Repository<Doctor> doctors = new Repository<>();
    private final Repository<Appointment> appointments = new Repository<>();
    private final Repository<Bill> bills = new Repository<>();

    public Repository<Patient> getPatients() {
        return patients;
    }

    public Repository<Doctor> getDoctors() {
        return doctors;
    }

    public Repository<Appointment> getAppointments() {
        return appointments;
    }

    public Repository<Bill> getBills() {
        return bills;
    }
}
