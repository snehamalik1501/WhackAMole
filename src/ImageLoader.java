import java.io.File;
import javax.swing.*;

public class ImageLoader {

    public static ImageIcon load(String path) {
        File f = new File(path);
        if (f.exists()) return new ImageIcon(path);
        return null;
    }
}

