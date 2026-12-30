package hms.model;

import java.time.LocalDate;

public class Patient extends Person {
    private static final long serialVersionUID = 1L;

    private final String gender;
    private String diagnosis;
    private boolean admitted;
    private LocalDate registeredOn;

    public Patient(String id, String name, int age, String phone, String gender, String diagnosis) {
        super(id, name, age, phone);
        if (gender == null || gender.isBlank()) {
            throw new IllegalArgumentException("Please select a gender.");
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis cannot be empty.");
        }
        this.gender = gender;
        this.diagnosis = diagnosis.trim();
        this.registeredOn = LocalDate.now();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public String getGender() {
        return gender;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public boolean isAdmitted() {
        return admitted;
    }

    public void setAdmitted(boolean admitted) {
        this.admitted = admitted;
    }

    public LocalDate getRegisteredOn() {
        return registeredOn;
    }

    @Override
    public Patient clone() {
        return (Patient) super.clone();
    }

    /** Duplicates this record for a new patient entry: new ID, registered today, not admitted. */
    public Patient copyWithId(String newId) {
        Patient copy = clone();
        copy.id = newId;
        copy.admitted = false;
        copy.registeredOn = LocalDate.now();
        return copy;
    }

    /** Static nested class implementing the Builder pattern. Diagnosis is optional. */
    public static class Builder {
        private final String id;
        private String name;
        private int age;
        private String phone;
        private String gender;
        private String diagnosis = "General checkup";

        public Builder(String id) {
            this.id = id;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder gender(String gender) {
            this.gender = gender;
            return this;
        }

        public Builder diagnosis(String diagnosis) {
            if (diagnosis != null && !diagnosis.isBlank()) {
                this.diagnosis = diagnosis;
            }
            return this;
        }

        public Patient build() {
            return new Patient(id, name, age, phone, gender, diagnosis);
        }
    }
}
