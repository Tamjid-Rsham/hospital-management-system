package hms.data;

import hms.exception.HospitalException;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves and loads any serializable object using Java object streams. */
public final class FileStorage {

    private FileStorage() {
    }

    public static synchronized <T extends Serializable> void save(T object, String path) throws HospitalException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(path)))) {
            out.writeObject(object);
        } catch (IOException e) {
            throw new HospitalException("Could not save data: " + e.getMessage(), e);
        }
    }

    public static synchronized <T> T load(String path, Class<T> type) throws HospitalException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(path)))) {
            return type.cast(in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new HospitalException("Could not load data: " + e.getMessage(), e);
        }
    }

    public static boolean exists(String path) {
        return Files.exists(Path.of(path));
    }
}
