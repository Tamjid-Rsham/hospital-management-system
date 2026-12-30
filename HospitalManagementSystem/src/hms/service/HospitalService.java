package hms.service;

import hms.data.FileStorage;
import hms.data.HospitalData;
import hms.exception.HospitalException;
import hms.model.Appointment;
import hms.model.AppointmentStatus;
import hms.model.Bill;
import hms.model.Department;
import hms.model.Doctor;
import hms.model.Patient;
import hms.model.Person;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Business logic layer. The GUI talks only to this class. */
public class HospitalService {
    private static final String DATA_FILE = "hospital.dat";
    private static final String REPORT_FILE = "hospital_report.txt";

    private final HospitalData data;

    public HospitalService() {
        this.data = loadOrSeed();
    }

    // ---------------------------------------------------------------- patients

    public Patient registerPatient(String name, int age, String phone, String gender, String diagnosis)
            throws HospitalException {
        Patient patient = new Patient.Builder(data.getPatients().nextId("P"))
                .name(name).age(age).phone(phone).gender(gender).diagnosis(diagnosis)
                .build();
        data.getPatients().add(patient);
        persist();
        return patient;
    }

    /** Copies an existing patient record (uses Cloneable) under a new ID. */
    public Patient duplicatePatient(String patientId) throws HospitalException {
        Patient copy = data.getPatients().get(patientId).copyWithId(data.getPatients().nextId("P"));
        data.getPatients().add(copy);
        persist();
        return copy;
    }

    public void setAdmitted(String patientId, boolean admitted) throws HospitalException {
        data.getPatients().get(patientId).setAdmitted(admitted);
        persist();
    }

    public void deletePatient(String patientId) throws HospitalException {
        boolean hasScheduled = !data.getAppointments()
                .search(a -> a.getPatientId().equals(patientId) && a.getStatus() == AppointmentStatus.SCHEDULED)
                .isEmpty();
        if (hasScheduled) {
            throw new HospitalException("This patient has scheduled appointments. Cancel them first.");
        }
        data.getPatients().remove(patientId);
        persist();
    }

    public List<Patient> getPatients() {
        return data.getPatients().findAll();
    }

    public List<Patient> searchPatients(String keyword) {
        String k = keyword.toLowerCase();
        return data.getPatients().search(p -> p.getName().toLowerCase().contains(k)
                || p.getId().toLowerCase().contains(k)
                || p.getDiagnosis().toLowerCase().contains(k));
    }

    // ----------------------------------------------------------------- doctors

    public Doctor addDoctor(String name, int age, String phone, Department department, double fee)
            throws HospitalException {
        Doctor doctor = new Doctor(data.getDoctors().nextId("D"), name, age, phone, department, fee);
        data.getDoctors().add(doctor);
        persist();
        return doctor;
    }

    public void setDoctorAvailable(String doctorId, boolean available) throws HospitalException {
        data.getDoctors().get(doctorId).setAvailable(available);
        persist();
    }

    public void deleteDoctor(String doctorId) throws HospitalException {
        boolean hasScheduled = !data.getAppointments()
                .search(a -> a.getDoctorId().equals(doctorId) && a.getStatus() == AppointmentStatus.SCHEDULED)
                .isEmpty();
        if (hasScheduled) {
            throw new HospitalException("This doctor has scheduled appointments. Cancel them first.");
        }
        data.getDoctors().remove(doctorId);
        persist();
    }

    public List<Doctor> getDoctors() {
        return data.getDoctors().findAll();
    }

    // ------------------------------------------------------------ appointments

    public Appointment bookAppointment(String patientId, String doctorId, LocalDate date, LocalTime time,
                                       String reason) throws HospitalException {
        if (patientId == null || doctorId == null || date == null || time == null) {
            throw new HospitalException("Select a patient, doctor, date and time.");
        }
        data.getPatients().get(patientId);
        Doctor doctor = data.getDoctors().get(doctorId);
        if (!doctor.isAvailable()) {
            throw new HospitalException("Dr. " + doctor.getName() + " is currently not available.");
        }
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new HospitalException("The appointment must be in the future.");
        }
        boolean clash = !data.getAppointments().search(a -> a.getDoctorId().equals(doctorId)
                && a.getDate().equals(date)
                && a.getTime().equals(time)
                && a.getStatus() == AppointmentStatus.SCHEDULED).isEmpty();
        if (clash) {
            throw new HospitalException("The doctor already has an appointment at that time.");
        }
        Appointment appointment = new Appointment(data.getAppointments().nextId("A"),
                patientId, doctorId, date, time, reason);
        data.getAppointments().add(appointment);
        persist();
        return appointment;
    }

    /** Completes the appointment and automatically generates the consultation bill. */
    public void completeAppointment(String appointmentId) throws HospitalException {
        Appointment appointment = requireScheduled(appointmentId);
        Doctor doctor = data.getDoctors().get(appointment.getDoctorId());
        appointment.setStatus(AppointmentStatus.COMPLETED);
        data.getBills().add(new Bill(data.getBills().nextId("B"), appointment.getPatientId(),
                "Consultation - Dr. " + doctor.getName(), doctor.getConsultationFee()));
        persist();
    }

    public void cancelAppointment(String appointmentId) throws HospitalException {
        requireScheduled(appointmentId).setStatus(AppointmentStatus.CANCELLED);
        persist();
    }

    private Appointment requireScheduled(String appointmentId) throws HospitalException {
        Appointment appointment = data.getAppointments().get(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new HospitalException("Only scheduled appointments can be changed.");
        }
        return appointment;
    }

    public List<Appointment> getAppointments() {
        return data.getAppointments().findAll().stream().sorted().toList();
    }

    public List<String> upcomingAppointmentSummaries(int limit) {
        LocalDate today = LocalDate.now();
        return getAppointments().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED && !a.getDate().isBefore(today))
                .limit(limit)
                .map(a -> a.getDate() + " " + a.getTime() + "  |  " + patientName(a.getPatientId())
                        + " with Dr. " + doctorName(a.getDoctorId()))
                .toList();
    }

    // ----------------------------------------------------------------- billing

    public Bill addCharge(String patientId, String description, double amount) throws HospitalException {
        if (patientId == null) {
            throw new HospitalException("Select a patient.");
        }
        data.getPatients().get(patientId);
        Bill bill = new Bill(data.getBills().nextId("B"), patientId, description, amount);
        data.getBills().add(bill);
        persist();
        return bill;
    }

    public void payBill(String billId) throws HospitalException {
        Bill bill = data.getBills().get(billId);
        if (bill.isPaid()) {
            throw new HospitalException("This bill is already paid.");
        }
        bill.markPaid();
        persist();
    }

    public List<Bill> getBills() {
        return data.getBills().findAll();
    }

    // -------------------------------------------------------------- statistics

    public long countAdmitted() {
        return data.getPatients().search(Patient::isAdmitted).size();
    }

    public long todaysAppointments() {
        LocalDate today = LocalDate.now();
        return data.getAppointments().search(a -> a.getDate().equals(today)
                && a.getStatus() != AppointmentStatus.CANCELLED).size();
    }

    public double revenueCollected() {
        return data.getBills().findAll().stream().filter(Bill::isPaid).mapToDouble(Bill::getAmount).sum();
    }

    public double pendingDues() {
        return data.getBills().findAll().stream().filter(b -> !b.isPaid()).mapToDouble(Bill::getAmount).sum();
    }

    public Map<Department, Long> appointmentsByDepartment() {
        Map<Department, Long> result = new EnumMap<>(Department.class);
        for (Appointment a : data.getAppointments().findAll()) {
            if (a.getStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }
            data.getDoctors().findById(a.getDoctorId())
                    .ifPresent(d -> result.merge(d.getDepartment(), 1L, Long::sum));
        }
        return result;
    }

    public String patientName(String id) {
        return data.getPatients().findById(id).map(Person::getName).orElse("Unknown");
    }

    public String doctorName(String id) {
        return data.getDoctors().findById(id).map(Person::getName).orElse("Unknown");
    }

    // ----------------------------------------------------------------- report

    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("HOSPITAL MANAGEMENT SYSTEM - SUMMARY REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().withNano(0)).append("\n\n");

        sb.append("PATIENTS (").append(data.getPatients().count()).append(")\n");
        for (Patient p : getPatients()) {
            sb.append(String.format("  %-6s %-22s %3d  %-10s %s%n", p.getId(), p.getName(), p.getAge(),
                    p.isAdmitted() ? "Admitted" : "Outpatient", p.getDiagnosis()));
        }
        sb.append("\nDOCTORS (").append(data.getDoctors().count()).append(")\n");
        for (Doctor d : getDoctors()) {
            sb.append(String.format("  %-6s %-22s %-18s $%.2f%n", d.getId(), d.getName(),
                    d.getDepartment(), d.getConsultationFee()));
        }
        sb.append("\nAPPOINTMENTS (").append(data.getAppointments().count()).append(")\n");
        for (Appointment a : getAppointments()) {
            sb.append(String.format("  %-6s %s %s  %-20s %-20s %s%n", a.getId(), a.getDate(), a.getTime(),
                    patientName(a.getPatientId()), doctorName(a.getDoctorId()), a.getStatus()));
        }
        sb.append(String.format("%nFINANCE%n  Collected: $%.2f%n  Pending:   $%.2f%n",
                revenueCollected(), pendingDues()));
        return sb.toString();
    }

    public String exportReport() throws HospitalException {
        try {
            Path path = Path.of(REPORT_FILE).toAbsolutePath();
            Files.writeString(path, generateReport());
            return path.toString();
        } catch (IOException e) {
            throw new HospitalException("Could not write report: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------- persistence

    /** synchronized: only one thread at a time may write the data file. */
    private synchronized void persist() throws HospitalException {
        FileStorage.save(data, DATA_FILE);
    }

    private HospitalData loadOrSeed() {
        if (FileStorage.exists(DATA_FILE)) {
            try {
                return FileStorage.load(DATA_FILE, HospitalData.class);
            } catch (HospitalException e) {
                System.err.println("Starting with fresh data. " + e.getMessage());
            }
        }
        HospitalData fresh = new HospitalData();
        seed(fresh);
        return fresh;
    }

    private void seed(HospitalData d) {
        try {
            d.getDoctors().add(new Doctor("D001", "Arif Rahman", 45, "01711000001", Department.CARDIOLOGY, 80));
            d.getDoctors().add(new Doctor("D002", "Sadia Karim", 38, "01711000002", Department.PEDIATRICS, 60));
            d.getDoctors().add(new Doctor("D003", "Imran Hossain", 50, "01711000003", Department.ORTHOPEDICS, 90));
            d.getPatients().add(new Patient("P001", "Nusrat Jahan", 32, "01811000001", "Female", "Hypertension"));
            d.getPatients().add(new Patient("P002", "Rafiq Ahmed", 58, "01811000002", "Male", "Knee pain"));
            d.getPatients().add(new Patient("P003", "Tania Akter", 7, "01811000003", "Female", "Seasonal flu"));
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            d.getAppointments().add(new Appointment("A001", "P001", "D001", tomorrow,
                    LocalTime.of(10, 0), "Blood pressure check"));
            d.getAppointments().add(new Appointment("A002", "P003", "D002", tomorrow,
                    LocalTime.of(11, 30), "Fever and cough"));
        } catch (HospitalException e) {
            throw new IllegalStateException("Seed data is invalid", e);
        }
    }
}
