package hms.model;

import java.io.Serializable;

/** Abstract base class for every person in the hospital (abstraction + inheritance). */
public abstract class Person implements Identifiable, Serializable, Cloneable {
    private static final long serialVersionUID = 1L;

    /** protected: subclasses (e.g. a copy of a Patient) may assign a new ID; outside classes cannot. */
    protected String id;
    private String name;
    private int age;
    private String phone;

    protected Person(String id, String name, int age, String phone) {
        this.id = id;
        setName(name);
        setAge(age);
        setPhone(phone);
    }

    /** Each subclass describes its own role (polymorphism). */
    public abstract String getRole();

    @Override
    public final String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getPhone() {
        return phone;
    }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public final void setAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        this.age = age;
    }

    public final void setPhone(String phone) {
        if (phone == null || !phone.trim().matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException("Phone must contain 7 to 15 digits.");
        }
        this.phone = phone.trim();
    }

    /** Shallow copy. All fields are Strings, primitives or immutable values, so a shallow copy is safe. */
    @Override
    public Person clone() {
        try {
            return (Person) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Person implements Cloneable", e);
        }
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
