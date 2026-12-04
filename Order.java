import java.awt.Image;

/** A customer's food request and movement state. */
public class Order {
    final Food food;
    final String customerName;
    final Image customerImage;
    final long createdAt = System.currentTimeMillis();
    double x = -120;
    boolean leaving;

    Order(Food food, String customerName, Image customerImage) {
        this.food = food;
        this.customerName = customerName;
        this.customerImage = customerImage;
    }
}
