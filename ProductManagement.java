import java.sql.*;
import java.util.*;

class Product {
    int id;
    String name;
    double price;
    int stock;

    Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    void display() {
        System.out.println(
            id + "  " + name + "  " + price + "  " + stock
        );
    }
}

public class ProductManagement {

    static ArrayList<Product> products = new ArrayList<>();
    static HashMap<Integer, Double> prices = new HashMap<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/shopping_company";
        String user = "root";
        String password = "mysql@123";

        try (Connection con =
                DriverManager.getConnection(url, user, password)) {

            System.out.println("Database connected");

            String sql = "SELECT * FROM products";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Product p = new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getDouble("price"),
                        rs.getInt("stock_quantity")
                    );

                    products.add(p);
                    prices.put(p.id, p.price);
                }
            }

        
            System.out.println("\nAll Products:");
            for (Product p : products) {
                p.display();
            }

        
            System.out.print("\nEnter product ID to search: ");
            int searchId = sc.nextInt();

            if (prices.containsKey(searchId)) {
                System.out.println("Price: " + prices.get(searchId));
            } else {
                System.out.println("Product not found");
            }

    
            System.out.println("\nProducts costing more than 5000:");
            for (Product p : products) {
                if (p.price > 5000) {
                    p.display();
                }
            }

        
            System.out.print("\nEnter product ID to update: ");
            int updateId = sc.nextInt();

            System.out.print("Enter new price: ");
            double newPrice = sc.nextDouble();

            if (newPrice < 0) {
                System.out.println("Invalid price");
            } else if (!prices.containsKey(updateId)) {
                System.out.println("Product not found");
            } else {
                String update =
                    "UPDATE products SET price = ? WHERE product_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(update)) {

                    ps.setDouble(1, newPrice);
                    ps.setInt(2, updateId);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        prices.put(updateId, newPrice);

                        for (Product p : products) {
                            if (p.id == updateId) {
                                p.price = newPrice;
                                break;
                            }
                        }

                        System.out.println("Price updated successfully");
                    } else {
                        System.out.println("No database record updated");
                    }
                }
            }

        
            System.out.println("\nFinal Product List:");
            for (Product p : products) {
                p.display();
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        sc.close();
    }
}