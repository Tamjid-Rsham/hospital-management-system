package hms.util;

/** Custom functional interface: a rule that says whether a value is acceptable. */
@FunctionalInterface
public interface Validator<T> {
    boolean isValid(T value);
}
