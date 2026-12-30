package hms.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Bill implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String patientId;
    private final String description;
    private final double amount;
    private final LocalDate issuedOn;
    private boolean paid;

    public Bill(String id, String patientId, String description, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        this.id = id;
        this.patientId = patientId;
        this.description = description.trim();
        this.amount = amount;
        this.issuedOn = LocalDate.now();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getIssuedOn() {
        return issuedOn;
    }

    public boolean isPaid() {
        return paid;
    }

    public void markPaid() {
        this.paid = true;
    }
}
