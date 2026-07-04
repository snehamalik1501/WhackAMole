import java.io.*;
import java.util.*;

public class HighScoreManager {

    private final File file = new File("scores.dat");

    public void save(List<Integer> scores) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(scores);
        } catch (Exception e) {
            System.out.println("Failed to save scores.");
        }
    }

    public List<Integer> load() {
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Integer>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
