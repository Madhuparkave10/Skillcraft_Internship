/**
 * Represents a product extracted from an e-commerce website.
 */
public class Product {

    private final String name;
    private final String price;
    private final int rating;

    public Product(String name, String price, int rating) {
        this.name = name;
        this.price = price;
        this.rating = rating;
    }

    public String getName() {
        return name;
    }

    public String getPrice() {
        return price;
    }

    public int getRating() {
        return rating;
    }
}
