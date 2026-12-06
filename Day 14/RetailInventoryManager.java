
import java.util.*;

// 1. Interface for Generic Repository
interface Identifiable {
    String getId();
}

// 2. Product Class with Comparable
class Product implements Identifiable, Comparable<Product> {

    private String sku;
    private String name;
    private String category;
    private int stock;
    private double price;

    Product(String sku, String name, String category,
            int stock, double price) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.price = price;
    }

    public String getId() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

    public double getPrice() {
        return price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    // Comparable: category, stock descending, name
    @Override
    public int compareTo(Product p) {

        int result = this.category.compareTo(p.category);

        if (result == 0) {
            result = Integer.compare(p.stock, this.stock);
        }

        if (result == 0) {
            result = this.name.compareTo(p.name);
        }

        return result;
    }

    public String toString() {
        return sku + " " + name + " " + category
                + " Stock: " + stock + " Price: " + price;
    }
}

// 3. Supplier Class
class Supplier implements Identifiable {

    private String supplierId;
    private String name;

    Supplier(String supplierId, String name) {
        this.supplierId = supplierId;
        this.name = name;
    }

    public String getId() {
        return supplierId;
    }

    public String toString() {
        return supplierId + " - " + name;
    }
}

// 4. Generic Repository with Bounded Type
class Repository<T extends Identifiable> {

    private Map<String, T> data = new HashMap<>();

    public void add(T item) {
        data.put(item.getId(), item);
    }

    public T find(String id) {
        return data.get(id);
    }

    public void remove(String id) {
        data.remove(id);
    }

    public void display() {
        for (T item : data.values()) {
            System.out.println(item);
        }
    }
}

// 5. Inventory Manager
class InventoryManager {

    private HashMap<String, Product> inventory =
            new HashMap<>();

    private ArrayDeque<String> activityLog =
            new ArrayDeque<>();

    private final int LOW_STOCK = 5;

    // Add product
    public void addProduct(Product p) {

        if (inventory.containsKey(p.getId())) {
            System.out.println("Product already exists");
            return;
        }

        inventory.put(p.getId(), p);

        addActivity("Added " + p.getName()
                + " Stock: " + p.getStock());
    }

    // Update stock
    public void updateStock(String sku, int newStock) {

        Product p = inventory.get(sku);

        if (p != null && newStock >= 0) {

            int oldStock = p.getStock();

            p.setStock(newStock);

            addActivity("Updated " + p.getName()
                    + " Stock: " + oldStock
                    + " -> " + newStock);
        }
    }

    // Remove product
    public void removeProduct(String sku) {

        Product p = inventory.remove(sku);

        if (p != null) {
            addActivity("Removed " + p.getName());
        }
    }

    // Low stock listing
    public void lowStockProducts() {

        System.out.println("\nLow Stock Products:");

        for (Product p : inventory.values()) {

            if (p.getStock() < LOW_STOCK) {
                System.out.println(p);
            }
        }
    }

    // Maintain last 10 activities
    private void addActivity(String activity) {

        activityLog.addFirst(activity);

        if (activityLog.size() > 10) {
            activityLog.removeLast();
        }
    }

    public void displayActivities() {

        System.out.println("\nRecent Stock Activities:");

        for (String activity : activityLog) {
            System.out.println(activity);
        }
    }

    public Collection<Product> getProducts() {
        return inventory.values();
    }
}

// Main Class
public class RetailInventoryManager {

    public static void main(String[] args) {

        // TASK 1: HashMap Inventory

        InventoryManager manager =
                new InventoryManager();

        manager.addProduct(
                new Product("P101", "Laptop",
                        "Electronics", 10, 50000));

        manager.addProduct(
                new Product("P102", "Mouse",
                        "Electronics", 3, 500));

        manager.addProduct(
                new Product("P103", "Chair",
                        "Furniture", 8, 2000));

        manager.addProduct(
                new Product("P104", "Table",
                        "Furniture", 4, 5000));

        manager.updateStock("P102", 6);

        manager.removeProduct("P104");

        manager.lowStockProducts();


        // TASK 2: Comparable and Comparator

        List<Product> products =
                new ArrayList<>(manager.getProducts());

        System.out.println("\nComparable Sorting:");

        Collections.sort(products);

        for (Product p : products) {
            System.out.println(p);
        }

        // Comparator: Sort by price ascending
        System.out.println("\nComparator Sorting:");

        products.sort(
                Comparator.comparingDouble(Product::getPrice)
        );

        for (Product p : products) {
            System.out.println(p);
        }


        // TASK 3: ArrayDeque Activity Log

        manager.displayActivities();


        // TASK 4: Generic Repository

        System.out.println("\nProduct Repository:");

        Repository<Product> productRepo =
                new Repository<>();

        productRepo.add(
                new Product("P105", "Keyboard",
                        "Electronics", 12, 1000));

        productRepo.display();

        System.out.println("\nSupplier Repository:");

        Repository<Supplier> supplierRepo =
                new Repository<>();

        supplierRepo.add(
                new Supplier("S101", "ABC Suppliers"));

        supplierRepo.add(
                new Supplier("S102", "XYZ Suppliers"));

        supplierRepo.display();


        // TASK 5: Autoboxing and Unboxing

        System.out.println("\nAutoboxing and Unboxing:");

        int a = 100;

        Integer obj = a;  // Autoboxing

        int b = obj;      // Unboxing

        System.out.println("Autoboxing: " + obj);
        System.out.println("Unboxing: " + b);


        // Integer Cache

        Integer x = 127;
        Integer y = 127;

        System.out.println("Integer Cache (127): "
                + (x == y));

        Integer m = 1000;
        Integer n = 1000;

        System.out.println("Integer Cache (1000): "
                + (m == n));

        System.out.println("Using equals(): "
                + m.equals(n));
    }
}
