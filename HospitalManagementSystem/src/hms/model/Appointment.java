package hms.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;

public class Appointment implements Identifiable, Comparable<Appointment>, Serializable {
    private static final long serialVersionUID = 1L;
    private static final Comparator<Appointment> ORDER =
            Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime);

    private final String id;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private final LocalTime time;
    private final String reason;
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    public Appointment(String id, String patientId, String doctorId, LocalDate date, LocalTime time, String reason) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.reason = (reason == null || reason.isBlank()) ? "Consultation" : reason.trim();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getReason() {
        return reason;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    @Override
    public int compareTo(Appointment other) {
        return ORDER.compare(this, other);
    }
}
