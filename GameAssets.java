import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

/** Loads game pictures, removes customer image backgrounds, and selects a Bengali font. */
public final class GameAssets {
    private GameAssets() { }
    static Image load(String path) {
        ImageIcon icon = new ImageIcon(path);
        return icon.getIconWidth() > 0 ? icon.getImage() : null;
    }

    static Font chooseBengaliFont() {
        String[] preferred = {"Nirmala UI", "Noto Sans Bengali", "Vrinda", "Arial Unicode MS"};
        String[] installed = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String candidate : preferred) {
            for (String family : installed) {
                if (candidate.equalsIgnoreCase(family)) return new Font(family, Font.BOLD, 22);
            }
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, 22);
    }

    static Image prepareCustomer(String path) {
        Image original = load(path);
        if (original == null) return null;
        int width = original.getWidth(null);
        int height = original.getHeight(null);
        if (width <= 0 || height <= 0) return original;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.drawImage(original, 0, 0, null);
        graphics.dispose();

        int[] queue = new int[width * height];
        int tail = 0;
        for (int x = 0; x < width; x++) {
            tail = addBackgroundPixel(image, x, 0, width, queue, tail);
            tail = addBackgroundPixel(image, x, height - 1, width, queue, tail);
        }
        for (int y = 1; y < height - 1; y++) {
            tail = addBackgroundPixel(image, 0, y, width, queue, tail);
            tail = addBackgroundPixel(image, width - 1, y, width, queue, tail);
        }
        for (int head = 0; head < tail; head++) {
            int pixel = queue[head];
            int x = pixel % width;
            int y = pixel / width;
            if (x > 0) tail = addBackgroundPixel(image, x - 1, y, width, queue, tail);
            if (x + 1 < width) tail = addBackgroundPixel(image, x + 1, y, width, queue, tail);
            if (y > 0) tail = addBackgroundPixel(image, x, y - 1, width, queue, tail);
            if (y + 1 < height) tail = addBackgroundPixel(image, x, y + 1, width, queue, tail);
        }

        // Rahat's white backdrop is enclosed between his trouser legs, so it
        // does not connect to the image border. Clear that pocket as well.
        if (path.endsWith("customer-boy.jpeg")) {
            tail = addBackgroundPixel(image, width / 2, (int) (height * 0.75), width, queue, 0);
            for (int head = 0; head < tail; head++) {
                int pixel = queue[head];
                int x = pixel % width;
                int y = pixel / width;
                if (x > 0) tail = addBackgroundPixel(image, x - 1, y, width, queue, tail);
                if (x + 1 < width) tail = addBackgroundPixel(image, x + 1, y, width, queue, tail);
                if (y > 0) tail = addBackgroundPixel(image, x, y - 1, width, queue, tail);
                if (y + 1 < height) tail = addBackgroundPixel(image, x, y + 1, width, queue, tail);
            }
        }

        int minX = width, minY = height, maxX = -1, maxY = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    minX = Math.min(minX, x); minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x); maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < minX || maxY < minY) return original;
        minX = Math.max(0, minX - 3); minY = Math.max(0, minY - 3);
        maxX = Math.min(width - 1, maxX + 3); maxY = Math.min(height - 1, maxY + 3);
        return image.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private static int addBackgroundPixel(BufferedImage image, int x, int y, int width, int[] queue, int tail) {
        int color = image.getRGB(x, y);
        int red = (color >>> 16) & 255, green = (color >>> 8) & 255, blue = color & 255;
        if (((color >>> 24) != 0) && red > 200 && green > 200 && blue > 190
                && Math.abs(red - green) < 42 && Math.abs(green - blue) < 42) {
            image.setRGB(x, y, color & 0x00ffffff);
            queue[tail++] = y * width + x;
        }
        return tail;
    }
}
