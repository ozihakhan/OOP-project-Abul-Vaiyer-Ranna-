import java.awt.Image;

/** One menu item and the key used to serve it. */
public class Food {
    final String name;
    final int key;
    final Image image;

    Food(String name, String path, int key) {
        this.name = name;
        this.key = key;
        this.image = GameAssets.load(path);
    }
}
